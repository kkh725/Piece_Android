# :feature:profile

```mermaid
graph TD
    profile[":feature:profile"]
    designsystem[":core:designsystem"]
    domain[":core:domain"]
    navigation[":core:navigation"]
    common-ui[":core:common-ui"]
    analytics[":core:analytics"]
    common[":core:common"]

    profile --> designsystem
    profile --> domain
    profile --> navigation
    profile --> common-ui
    profile --> analytics
    profile --> common
    designsystem --> common-ui
    analytics --> navigation
    domain --> common
```
