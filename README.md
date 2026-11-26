# kramjav

Baseline Java project for hosting web services, built with Spring Boot and backed by a local Ollama service.

## Requirements

- Java 25 (latest LTS)
- Local Ollama instance running on the same machine, typically on `http://127.0.0.1:11434`
- A model pulled into Ollama, for example `llama3.2`

## Run locally

```powershell
.\mvnw.cmd spring-boot:run
```

The service starts on `http://localhost:8080`.

## Endpoints

- `GET /api/v1/status` — baseline service status payload
- `GET /actuator/health` — Spring Boot health endpoint
- `POST /api/v1/ai/chat` — send a prompt or message list to the local Ollama service
- `POST /api/v1/decision` (also `/api/v1/ai/decision`) — ask Ollama for a yes/no or multiple-choice decision

By default, AI requests are rejected while this PC has recent local user activity so Ollama load can be offloaded to another machine. Disable this by setting `ollama.reject-requests-when-pc-active=false`. The activity lookback window is configured with `ollama.activity-window-seconds` (default: `60`).

Requests to Ollama also time out after `ollama.request-timeout-seconds` (default: `20`), and if the request hangs or the response is invalid the service performs a best-effort reset by issuing `ollama stop <model>` before retrying once (the retry naturally reloads the model).

Ollama request metrics can be recorded locally by setting `ollama.metrics-enabled=true` and optionally overriding the path with `ollama.metrics-file=/path/to/ollama-metrics.json`. The file stores successful request counts, failed request counts grouped by failure reason, and aggregate processing time statistics such as total, average, minimum, maximum, and last request duration in milliseconds.

### AI request payload

```json
{
  "model": "llama3.2",
  "messages": [
    { "role": "system", "content": "Answer concisely and in plain English." },
    { "role": "user", "content": "What is the purpose of kramjav?" }
  ],
  "system": "Optional extra instructions prepended to messages[0].content."
}
```

`messages[0]` must be a `system` message. If it is not, but the top-level `system` key is present, the service inserts that `system` content as `messages[0]` and logs a warning with payload details. If neither condition is true, the request is rejected before calling Ollama and the payload is logged. If any later `messages[i]` have role `system`, they are converted to `user` messages with content prefixed by `System: ` and a warning log is emitted with the original and normalized payload.

If `model` is not provided or cannot be resolved, the service falls back to `ollama.default-model` from `application.properties` (default: `llama3.2`). The service calls the local Ollama API on the same machine, so it does not require any external network access.

### Decision request payload

Yes/no:

```json
{
  "model": "llama3.2",
  "prompt": "I was charged twice for my subscription, please return the extra $20.",
  "ask": "Is a refund being requested?"
}
```

Returns:

```json
{"boolean":true,"certainty":97,"model":"llama3.2","provider":"ollama"}
```

Multiple choice:

```json
{
  "model": "llama3.2",
  "prompt": "The app crashes every time I export a PDF.",
  "ask": "Which team should handle this?",
  "choices": {
    "billing": "Payments, invoices, and refunds",
    "technical": "Software bugs, crashes, and errors",
    "general": "Account questions or feedback"
  }
}
```

Returns:

```json
{"choice":"technical","certainty":91,"model":"llama3.2","provider":"ollama"}
```

## Windows service startup

There are Windows startup scripts in the `scripts` directory:

- `scripts\start-kramjav-service.cmd` — direct Windows startup script that calls `java -jar`
- `scripts\start-kramjav-service.ps1` — PowerShell version for interactive or service-setup scenarios
- `scripts\install-kramjav-service.ps1` — installs the application as a Windows service using NSSM

Example:

```powershell
.\scripts\install-kramjav-service.ps1 -ServiceName "KramjavAI"
```

The scripts build the jar before installation or startup, and then launch the Spring Boot application against the local Ollama service.

## Run tests

```powershell
.\mvnw.cmd test
```
