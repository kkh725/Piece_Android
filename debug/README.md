# :debug

```mermaid
graph TD
    debug[":debug"]
    designsystem[":core:designsystem"]
    common-ui[":core:common-ui"]
    analytics[":core:analytics"]
    navigation[":core:navigation"]

    debug --> designsystem
    debug --> common-ui
    debug --> analytics
    debug --> navigation
    designsystem --> common-ui
    analytics --> navigation
```
