package com.batchbeam.common.campaign;

/**
 * Builds the hidden preheader block that inbox clients read as the preview snippet.
 * The filler after the text keeps clients from pulling body text into the remaining snippet space.
 */
public final class Preheader {

    private static final String STYLE = "display:none;font-size:1px;line-height:1px;max-height:0;max-width:0;"
            + "opacity:0;overflow:hidden;mso-hide:all;color:transparent";
    private static final String FILLER = "&#847;&zwnj;&nbsp;".repeat(100);

    private Preheader() {}

    /** Returns html with the preheader prepended (inside &lt;body&gt; if present); html unchanged when text is blank. */
    public static String inject(String html, String previewText) {
        if (previewText == null || previewText.isBlank()) return html;
        String block = "<div style=\"" + STYLE + "\">" + escape(previewText.strip()) + FILLER + "</div>";
        if (html == null) return block;
        int body = indexOfBodyOpen(html);
        return body < 0 ? block + html : html.substring(0, body) + block + html.substring(body);
    }

    private static int indexOfBodyOpen(String html) {
        int start = html.toLowerCase().indexOf("<body");
        if (start < 0) return -1;
        int end = html.indexOf('>', start);
        return end < 0 ? -1 : end + 1;
    }

    // Braces are left alone so {{variables}} in the preview text still get substituted afterwards.
    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
