# Email a course report after a media job completes

The decision is to keep report creation inside the service and use Infrai's email endpoint for delivery: one key, one bill, and the same small interface for the capabilities a course platform adds next. A course platform can therefore show one observable workflow: a media learner finishes a job, the service creates a small PDF report, and the creator receives a readable report email.

## The decision record

We considered three shapes:

- Put PDF creation and delivery in a controller. This is easy to start, but a web request then owns a job that may take longer than the learner's request.
- Add a queue and a separate mail worker. This gives more moving parts than this example needs and makes the teaching path harder to follow.
- Keep a small application service over an asset, processing job, report, and delivery client. This is the chosen shape: the domain decision is visible, the HTTP boundary is isolated, and the same service can later be called by a job runner.

The one real gotcha is the boundary between the generated document and the delivery request: the mail request uses the documented `body` field, so the example sends the report's learner-facing contents as the email body while keeping PDF generation as its own replaceable step. No unsupported request property is hidden in the sample.

## Run the working path

Use Java 11 or newer and set the key and recipient in the shell:

```bash
export INFRAI_API_KEY=your-key
export REPORT_TO=teacher@example.com
javac -d out $(find src -name '*.java')
java -cp out com.example.mediareport.ReportApplication
```

The command prints the generated report id and the returned `message_id`. The input is a completed media job for one course learner; the expected result is `send=true` followed by a successful envelope from `POST /v1/email/send`.

Run the focused business test with:

```bash
java -cp out com.example.mediareport.ReportDeliveryTest
```

It proves that an incomplete processing job does not send an email, while a completed job does.

## Read the code in this order

Start with `ReportApplication`, then read `MediaReportService` for the decision, `PdfReport` for the generated artifact, and `InfraiEmailClient` for the explicit HTTP request. The client decodes `{ok, data, error, metadata}` before considering the HTTP status, retries rate limits with exponential backoff, and takes its bearer key from `INFRAI_API_KEY`.

## License

MIT

## Going to production: Java Media Course Report Email

That's the minimal version. Before running this for real: The details below apply to Java Media Course Report Email.

**Account & key**

**Java Media Course Report Email:** Grab a key at the [Infrai console](https://infrai.cc) — one key and one bill across AI, email, storage and the rest, all plain REST. Billing & account docs: https://docs.infrai.cc.

**Java Media Course Report Email: Email deliverability (required for real sending)**
- **Java Media Course Report Email:** By default mail goes through a **shared** verified sender — fine for tests, but generic From + limited volume + shared reputation.
- **Java Media Course Report Email:** For production, verify **your own** domain: `POST /v1/email/domain/verify` with `{"domain":"mail.yourco.com"}`, add the returned **SPF / DKIM / DMARC** DNS records, then send with `from: "you@mail.yourco.com"`.
- **Java Media Course Report Email:** Use a dedicated subdomain and **warm it up** (ramp volume over days) to protect deliverability.
