# :presentation

```mermaid
graph TD
    presentation[":presentation"]
    onboarding[":feature:onboarding"]
    auth[":feature:auth"]
    setting[":feature:setting"]
    matching[":feature:matching"]
    profile[":feature:profile"]
    notification[":feature:notification"]
    store[":feature:store"]
    common[":core:common"]
    debug[":debug"]

    presentation --> onboarding
    presentation --> auth
    presentation --> setting
    presentation --> matching
    presentation --> profile
    presentation --> notification
    presentation --> store
    presentation --> common
    presentation --> debug
```
