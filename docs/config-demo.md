# Configuration demo

I used the same JAR for all four runs and stopped it between runs.

```bash
java -jar build/libs/catalog-service-0.0.1-SNAPSHOT.jar '--polar.greeting=Welcome from CLI'
# In another terminal
curl -s localhost:9001/
# Welcome from CLI
```

```bash
java '-Dpolar.greeting=Welcome from JVM' -jar build/libs/catalog-service-0.0.1-SNAPSHOT.jar
# In another terminal
curl -s localhost:9001/
# Welcome from JVM
```

```bash
POLAR_GREETING='Welcome from ENV' java -jar build/libs/catalog-service-0.0.1-SNAPSHOT.jar
# In another terminal
curl -s localhost:9001/
# Welcome from ENV
```

```bash
java '-Dpolar.greeting=Welcome from JVM' -jar build/libs/catalog-service-0.0.1-SNAPSHOT.jar '--polar.greeting=Welcome from CLI'
# In another terminal
curl -s localhost:9001/
# Welcome from CLI
```
The command-line value won when both were set.
