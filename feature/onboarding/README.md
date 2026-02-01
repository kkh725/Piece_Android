# :feature:onboarding

```mermaid
graph TD
    onboarding[":feature:onboarding"]
    designsystem[":core:designsystem"]
    domain[":core:domain"]
    navigation[":core:navigation"]
    common-ui[":core:common-ui"]
    analytics[":core:analytics"]
    common[":core:common"]

    onboarding --> designsystem
    onboarding --> domain
    onboarding --> navigation
    onboarding --> common-ui
    onboarding --> analytics
    designsystem --> common-ui
    analytics --> navigation
    domain --> common
```
