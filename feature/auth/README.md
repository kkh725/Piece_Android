# :feature:auth

```mermaid
graph TD
    auth[":feature:auth"]
    designsystem[":core:designsystem"]
    domain[":core:domain"]
    navigation[":core:navigation"]
    common-ui[":core:common-ui"]
    analytics[":core:analytics"]
    common[":core:common"]

    auth --> designsystem
    auth --> domain
    auth --> navigation
    auth --> common-ui
    auth --> analytics
    auth --> common
    designsystem --> common-ui
    analytics --> navigation
    domain --> common
```
