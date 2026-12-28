# Course catalogue performance

Run the README benchmark on a local test copy. The 12 sample records plus 988 synthetic courses give 1,000 records, of which 495 match Data.

In Chromium 131, disable cache and use the Network panel to measure the main document. These observations used DevTools Network.requestWillBeSent and Network.loadingFinished events on localhost, with one warm-up excluded and five requests per condition. The timings.json keys combine the query (empty or Data) and baseline parameter (true for all rows, false for 20).

| Query | All rows, median ms | First 20, median ms |
| --- | ---: | ---: |
| Empty | 70.0 | 22.2 |
| Data | 39.0 | 21.0 |

Pagination reduces the HTML and database rows returned to the client for the first page. The database still has to find and count matches. Local measurements do not predict concurrent throughput. Test with realistic request mixes and record tail latency and database pool waits before planning for 100 users.
