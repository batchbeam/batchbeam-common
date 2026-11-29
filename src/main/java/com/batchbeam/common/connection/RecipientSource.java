package com.batchbeam.common.connection;

import com.batchbeam.common.campaign.filter.FilterAliases;
import com.batchbeam.common.campaign.filter.FilterSource;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Where a connection's recipients come from: auth.users (through the _batchbeam.user_emails view) or the email
 * table picked in Settings, optionally joined to the profile table. Every query that lists, counts or sends to
 * recipients must use the same FROM clause and aliases, or the audience shown and the audience sent to drift apart.
 */
public final class RecipientSource {

    public static final String AUTH = "auth";
    public static final String EMAIL = "email";
    public static final String LINKED = "linked";

    private static final Pattern IDENTIFIER = Pattern.compile("[a-zA-Z_]\\w*");

    private final boolean authMode;
    private final boolean hasLinkedProfile;
    private final boolean profileIsEmailTable;
    private final String profileSchema;
    private final String profileTable;
    private final String profileIdColumn;
    private final String emailSchema;
    private final String emailTable;
    private final String emailIdColumn;
    private final String emailColumn;

    private RecipientSource(Connection connection) {
        this.authMode = connection.getEmailColumn() == null;
        this.profileSchema = connection.getUserTableSchema();
        this.profileTable = connection.getUserTableName();
        this.profileIdColumn = connection.getUserIdColumn();
        this.emailSchema = connection.getEmailTableSchema();
        this.emailTable = connection.getEmailTableName();
        this.emailIdColumn = connection.getEmailTableIdColumn();
        this.emailColumn = connection.getEmailColumn();
        // Joining the email table to itself would make every unqualified column ambiguous.
        this.profileIsEmailTable = !authMode && profileTable != null
                && profileTable.equals(emailTable) && Objects.equals(profileSchema, emailSchema);
        this.hasLinkedProfile = profileTable != null && !profileIsEmailTable;
    }

    public static RecipientSource of(Connection connection) {
        return new RecipientSource(connection);
    }

    public boolean authMode() {
        return authMode;
    }

    public boolean hasLinkedProfile() {
        return hasLinkedProfile;
    }

    public boolean profileIsEmailTable() {
        return profileIsEmailTable;
    }

    public String idExpr() {
        return authMode ? AUTH + ".\"id\"" : EMAIL + "." + quote(emailIdColumn, "email table id column");
    }

    public String emailExpr() {
        return authMode ? AUTH + ".\"email\"" : EMAIL + "." + quote(emailColumn, "email column");
    }

    /** FROM clause with the profile table joined when {@code joinProfile} and there is a separate one to join. */
    public String from(boolean joinProfile) {
        String base = authMode
                ? "_batchbeam.user_emails " + AUTH
                : quote(emailSchema, "email table schema") + "." + quote(emailTable, "email table") + " " + EMAIL;
        if (!joinProfile || !hasLinkedProfile) return base;
        String profile = quote(profileSchema, "profile schema") + "." + quote(profileTable, "profile table");
        String on = LINKED + "." + quote(profileIdColumn, "profile id column") + " = " + idExpr();
        // auth.users always has the row, so an inner join matches the profile filter semantics there.
        return base + (authMode ? " JOIN " : " LEFT JOIN ") + profile + " " + LINKED + " ON " + on;
    }

    public FilterAliases filterAliases() {
        return source -> {
            if (source == FilterSource.PROFILE_TABLE) return hasLinkedProfile ? LINKED : EMAIL;
            return authMode ? AUTH : EMAIL;
        };
    }

    private static String quote(String identifier, String label) {
        if (identifier == null || !IDENTIFIER.matcher(identifier).matches()) {
            throw new IllegalArgumentException("Invalid " + label + ": " + identifier);
        }
        return "\"" + identifier + "\"";
    }
}
