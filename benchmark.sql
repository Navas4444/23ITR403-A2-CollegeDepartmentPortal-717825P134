USE college;
INSERT INTO courses(code,title,credits,semester,room,capacity,department_id)
WITH RECURSIVE seq(n) AS (SELECT 1 UNION ALL SELECT n+1 FROM seq WHERE n<988)
SELECT CONCAT('TEST',LPAD(n,4,'0')),CONCAT(IF(MOD(n,2)=0,'Data Systems ','Networks '),n),
3,4,'A201',45,1+MOD(n,3) FROM seq;
