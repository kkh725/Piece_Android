# :feature:setting

```mermaid
graph TD
    setting[":feature:setting"]
    designsystem[":core:designsystem"]
    domain[":core:domain"]
    navigation[":core:navigation"]
    common-ui[":core:common-ui"]
    analytics[":core:analytics"]
    common[":core:common"]

    setting --> designsystem
    setting --> domain
    setting --> navigation
    setting --> common-ui
    setting --> analytics
    setting --> common
    designsystem --> common-ui
    analytics --> navigation
    domain --> common
```
