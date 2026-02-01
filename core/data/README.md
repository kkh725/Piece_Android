# :core:data

```mermaid
graph TD
    data[":core:data"]
    domain[":core:domain"]
    network[":core:network"]
    datastore[":core:datastore"]
    common[":core:common"]

    data --> domain
    data --> network
    data --> datastore
    data --> common
    network --> domain
    network --> common
    datastore --> domain
    domain --> common
```
