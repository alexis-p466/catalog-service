# Bonus questions

1. Bundling Tomcat in the JAR lets each instance run and scale independently.
2. The 51st request waits for a free thread. Cloud apps favor adding instances over raising the 50-thread limit.
3. ConcurrentHashMap lets Tomcat threads safely read and write books at the same time.
4. A duplicate ISBN breaks a catalog rule (422). The API uses 400 for invalid input.
5. @WebMvcTest runs faster but can miss bugs between the controller and the real service.
6. Fast feedback catches regressions early. Move slow tests to the acceptance stage.
