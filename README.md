# College Department Portal

23ITR403 · Assignment 2 · Navas A · 717825P134 · CSE · Individual

## Run in Eclipse

1. Install JDK 17 or 21, Eclipse Enterprise Java with Maven integration, and MySQL 8. Use a local development account with rights on the project database.
2. Choose File → Import → Maven → Existing Maven Projects. Select this directory, then Maven → Update Project. Set the Java compiler to 17.
3. In the run configuration's Environment tab set DB_USER and DB_PASSWORD to your MySQL account values. Keep credentials out of Git. MySQL should listen on localhost port 3306.

4. In MySQL Workbench execute `CREATE DATABASE IF NOT EXISTS college;`. Run com.college.Portal as a Java Application or use mvn spring-boot:run. Wait for JPA to create the tables. Run sample.sql once on empty tables.
5. Open http://localhost:8080/. Stop Assignment 1 first if it uses the same port.

## Features and checks

- Maintain departments and courses. Click a department to see its courses. Select a department from the course dropdown.
- Try deleting a populated department or entering six credits. PortalService rejects both. Try capacity 150 to check @Valid. The two extra course fields are room (required, up to 20 characters) and capacity (1–120).
- Digit 4. The JPQL search checks title and department name. Try Electronics and Data. Course codes and department names are unique.
- Viva practice. Explain the owning side of the relationship and how to change the page size in PortalService.

## Performance experiment

Use an isolated copy with only the 12 sample courses. Run benchmark.sql once to add 988 rows. Compare /courses?baseline=true and /courses?baseline=false, then append &q=Data to each. In Chromium Network disable cache and compare document request timings. The baseline is for local measurement only. Remove test rows afterwards using `DELETE FROM courses WHERE code REGEXP '^TEST[0-9]{4}$';` only on this isolated copy.

![Courses](screens/catalogue.png)
![Department detail](screens/detail.png)
![Deletion rule](screens/rule.png)

## Disclosure

ChatGPT (Codex) generated the project code, synthetic data, test procedures and report draft. The student should identify their own changes and describe any further assistance when submitting. This classroom prototype is intended for local use with fictional records.
