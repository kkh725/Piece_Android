# :feature:notification

```mermaid
graph TD
    notification[":feature:notification"]
    designsystem[":core:designsystem"]
    domain[":core:domain"]
    navigation[":core:navigation"]
    common-ui[":core:common-ui"]
    analytics[":core:analytics"]
    common[":core:common"]

    notification --> designsystem
    notification --> domain
    notification --> navigation
    notification --> common-ui
    notification --> analytics
    notification --> common
    designsystem --> common-ui
    analytics --> navigation
    domain --> common
```
