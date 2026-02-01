```mermaid
graph TD
    _app[":app"]
    _app --> _core_common
    _app --> _core_data
    _app --> _core_domain
    _app --> _debug
    _app --> _presentation
    _benchmarks[":benchmarks"]
    _core_analytics[":core:analytics"]
    _core_analytics --> _core_navigation
    _core_billing[":core:billing"]
    _core_billing --> _core_network
    _core_common[":core:common"]
    _core_common_ui[":core:common-ui"]
    _core_data[":core:data"]
    _core_data --> _core_common
    _core_data --> _core_datastore
    _core_data --> _core_domain
    _core_data --> _core_network
    _core_datastore[":core:datastore"]
    _core_datastore --> _core_domain
    _core_designsystem[":core:designsystem"]
    _core_designsystem --> _core_common_ui
    _core_domain[":core:domain"]
    _core_domain --> _core_common
    _core_navigation[":core:navigation"]
    _core_network[":core:network"]
    _core_network --> _core_common
    _core_network --> _core_domain
    _core_testing[":core:testing"]
    _core_testing --> _core_domain
    _debug[":debug"]
    _debug --> _core_analytics
    _debug --> _core_common_ui
    _debug --> _core_designsystem
    _debug --> _core_navigation
    _feature_auth[":feature:auth"]
    _feature_auth --> _core_analytics
    _feature_auth --> _core_common
    _feature_auth --> _core_common_ui
    _feature_auth --> _core_designsystem
    _feature_auth --> _core_domain
    _feature_auth --> _core_navigation
    _feature_matching[":feature:matching"]
    _feature_matching --> _core_analytics
    _feature_matching --> _core_billing
    _feature_matching --> _core_common
    _feature_matching --> _core_common_ui
    _feature_matching --> _core_designsystem
    _feature_matching --> _core_domain
    _feature_matching --> _core_navigation
    _feature_notification[":feature:notification"]
    _feature_notification --> _core_analytics
    _feature_notification --> _core_common
    _feature_notification --> _core_common_ui
    _feature_notification --> _core_designsystem
    _feature_notification --> _core_domain
    _feature_notification --> _core_navigation
    _feature_onboarding[":feature:onboarding"]
    _feature_onboarding --> _core_analytics
    _feature_onboarding --> _core_common_ui
    _feature_onboarding --> _core_designsystem
    _feature_onboarding --> _core_domain
    _feature_onboarding --> _core_navigation
    _feature_profile[":feature:profile"]
    _feature_profile --> _core_analytics
    _feature_profile --> _core_common
    _feature_profile --> _core_common_ui
    _feature_profile --> _core_designsystem
    _feature_profile --> _core_domain
    _feature_profile --> _core_navigation
    _feature_setting[":feature:setting"]
    _feature_setting --> _core_analytics
    _feature_setting --> _core_common
    _feature_setting --> _core_common_ui
    _feature_setting --> _core_designsystem
    _feature_setting --> _core_domain
    _feature_setting --> _core_navigation
    _feature_store[":feature:store"]
    _feature_store --> _core_analytics
    _feature_store --> _core_billing
    _feature_store --> _core_common
    _feature_store --> _core_common_ui
    _feature_store --> _core_designsystem
    _feature_store --> _core_domain
    _feature_store --> _core_navigation
    _presentation[":presentation"]
    _presentation --> _core_analytics
    _presentation --> _core_common
    _presentation --> _core_common_ui
    _presentation --> _core_designsystem
    _presentation --> _core_domain
    _presentation --> _core_navigation
    _presentation --> _debug
    _presentation --> _feature_auth
    _presentation --> _feature_matching
    _presentation --> _feature_notification
    _presentation --> _feature_onboarding
    _presentation --> _feature_profile
    _presentation --> _feature_setting
    _presentation --> _feature_store
```