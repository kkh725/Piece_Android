# :core:billing

```mermaid
graph TD
    billing[":core:billing"]
    network[":core:network"]
    domain[":core:domain"]
    common[":core:common"]

    billing --> network
    network --> domain
    network --> common
    domain --> common
```
