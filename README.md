# batchbeam-common

Shared domain library for BatchBeam. Contains JPA entities, repositories, and domain models used across all three services.

## Contents

- JPA entities — `Account`, `Campaign`, `CampaignRecipient`, `Connection`, `OutboxEntry`, `Session`, `Suppression`, and more
- Spring Data repositories
- Domain enums — `CampaignStatus`, `RecipientStatus`, `OutboxStatus`, `Plan`, `PlanFeature`
- Plan enforcement — `PlanStrategy`, `FreePlanStrategy`, `StarterPlanStrategy`, `ProPlanStrategy`
- Shared exceptions — `PlanLimitExceededException`

## Usage

Published to GitHub Packages. Add to `pom.xml`:

```xml
<dependency>
    <groupId>com.broadcastmail</groupId>
    <artifactId>broadcastmail-common</artifactId>
    <version>1.1-SNAPSHOT</version>
</dependency>
```

See [DEVELOPERS.md](DEVELOPERS.md) for local development setup.

## Contributing

See [CONTRIBUTING.md](https://github.com/batchbeam/.github/blob/main/CONTRIBUTING.md).

## License

Copyright (C) 2026 BatchBeam

Licensed under the [GNU Affero General Public License v3.0](LICENSE).
