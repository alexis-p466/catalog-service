# Practicum 2 bonus answers

1. Profiles named dev and prod tie features to environments and hide which features are enabled.
2. The JVM property wins. Environment variables let each deployment set the greeting without changing the JAR or launch command.
3. PostgreSQL stores all catalog data, so any of the three instances can handle the next request.
4. Testing on PostgreSQL catches SQL and constraint errors that H2 can miss.
5. Editing an applied migration changes its checksum, so Flyway validation fails.
6. JdbcAggregateTemplate sets up data independently of the repository under test.
