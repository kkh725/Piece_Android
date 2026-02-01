# :app

```mermaid
graph TD
    app[":app"]
    presentation[":presentation"]
    data[":core:data"]
    domain[":core:domain"]
    common[":core:common"]
    debug[":debug"]

    app --> presentation
    app --> data
    app --> domain
    app --> common
    app --> debug
```
