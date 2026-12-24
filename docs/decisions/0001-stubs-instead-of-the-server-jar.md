# 1. Compile against stubs instead of the server jar

Status: accepted, 2026-12-23

The `v1_8_R3` module needs classes from the CraftBukkit server. That jar may not be redistributed, so Spigot's own Maven repository does not have it, and building it with BuildTools takes every contributor and build machine a long time.

`v1_8_R3-stubs` declares only the members this project uses, as native methods without code. That includes the few classes of Mojang's `authlib` inside the server, so the build needs no repository for it. It is never shipped. A wrong stub would compile and then fail on a server, so `StubsMatchTheServerTest` compares every stub with `run/spigot.jar`, and the tests in `toolkit` run the module on the real classes. Both are skipped when the jar is missing: run them with the jar after changing a stub.

The alternative is a repository that hosts the server jar unofficially. That would remove the stubs, but tie the build to a third party.
