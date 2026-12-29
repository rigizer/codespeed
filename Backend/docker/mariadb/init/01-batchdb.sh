#!/bin/bash
# 볼륨이 비어 있는 첫 기동에만 실행된다. coredb는 MARIADB_DATABASE로 생성된다.
docker_process_sql <<-SQL
	CREATE DATABASE IF NOT EXISTS batchdb CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
	GRANT ALL PRIVILEGES ON batchdb.* TO '${MARIADB_USER}'@'%';
SQL
