# :feature:matching

```mermaid
graph TD
    matching[":feature:matching"]
    designsystem[":core:designsystem"]
    domain[":core:domain"]
    navigation[":core:navigation"]
    common-ui[":core:common-ui"]
    analytics[":core:analytics"]
    common[":core:common"]
    billing[":core:billing"]
    network[":core:network"]

    matching --> designsystem
    matching --> domain
    matching --> navigation
    matching --> common-ui
    matching --> analytics
    matching --> common
    matching --> billing
    designsystem --> common-ui
    analytics --> navigation
    billing --> network
    network --> domain
    network --> common
    domain --> common
```
