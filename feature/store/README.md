# :feature:store

```mermaid
graph TD
    store[":feature:store"]
    designsystem[":core:designsystem"]
    domain[":core:domain"]
    navigation[":core:navigation"]
    common-ui[":core:common-ui"]
    analytics[":core:analytics"]
    common[":core:common"]
    billing[":core:billing"]
    network[":core:network"]

    store --> designsystem
    store --> domain
    store --> navigation
    store --> common-ui
    store --> analytics
    store --> common
    store --> billing
    designsystem --> common-ui
    analytics --> navigation
    billing --> network
    network --> domain
    network --> common
    domain --> common
```
