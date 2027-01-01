# Jay server

The server keeps groups, shared alarms, timers and responses in sync. It needs PostgreSQL, a web process and a background worker.

For a local setup, follow [Local development](../docs/server.md#local-development). You can use a virtual environment or start the server and a development database with Docker Compose. The [test runner](../docs/server.md#tests) creates its own temporary database.

## Deployment

[Configure the server](../docs/server.md#configuration) and [deploy the web process and worker](../docs/server.md#deployment) from the same version. See [Shared sounds](../docs/server.md#shared-sounds-on-your-own-server) for storage and upload settings.

## Performance

Use the [performance guide](../docs/server.md#performance) to check capacity and test the app on a device.
