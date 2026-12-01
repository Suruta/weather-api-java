# Moving from weather alert platform to Reddit clone

## Git commands, frequently used

```cmd
git status - check current rep. status
git add <file name> - add the file to the project
git commit -m "<message>" - save changes and give description
git push origin main - push changes to remote repository
```
```cmd
git checkout -b <branch name> - create a new branch
git checkout <branch name> - switch between branches
git branch -d <branch name> - delete branch locally
```
```cmd
git push -u origin <branch name> - push secondary branch to remove rep
```

## Health check

run SpringBoot: `mvn spring-boot:run`  
reload Maven after installing dependency: `mvn clean complie` or `mvn install`  

## Create db before connecting jdbc

```sql
CREATE DATABASE reddit_db;
CREATE USER reddit_admin WITH PASSWORD '12345678';
ALTER DATABASE <db name> OWNER TO reddit_admin;
```
give all permissions before running jdbc
```sql
GRANT ALL ON SCHEMA public TO reddit_admin;
```

## flyway migration

If had errors after running migration, reset the `public` schema
```sql
DROP SCHEMA public CASCADE;
CREATE SCHEMA public;
```

If db user is n't owner of schema:
```sql
GRANT ALL ON SCHEMA public TO public;
```

Update desired user manually with psql
```sql
UPDATE users SET role = 'ADMIN' WHERE user_id = 1
```

## If you accidentally commited to non-desired branch do this

```cmd
# 1. Create dev from your current state (keeps the commit)
git checkout dev
git cherry-pick main        # applies the latest commit onto dev
```

```cmd
# 2. Remove the commit from main
git checkout main
git reset --hard HEAD~1     # use HEAD~N if you made N commits
```

### kafka

pull the image
```cmd
docker pull lensesio/fast-data-dev
```

run the kafka cluster
```cmd
docker run --rm -d \
	--network kafka-net \
	-p 2181:2181 \
	-p 3030:3030 \
	-p 9092:9092 \
	-p 8081:8081 \
	-p 8082:8082 \
	-e ADV_HOST_kafka-cluster \
	--name kafka-cluster \
	lensesio/fast-data-dev
```

run the kafka ui
```cmd
docker run --rm -d \
	--network kafka-net \
	-p 8080:8080 \
	-e DYNAMIC_CONFIG_ENABLED=true \
	--name kafka-ui \
	kafbat/kafka-ui
```

<!-- pull the image(the project was transfered to kafbat/kafka-ui)
```cmd
docker run --rm -d \
	--network kafka-net \
	-p 7000:8080 \
	-e DYNAMIC_CONFIG_ENABLED=true \
	--name kafka-ui \
	provectuslabs/kafka-ui
``` -->













