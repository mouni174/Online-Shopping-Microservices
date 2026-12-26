#!/bin/sh
set -eu

mysql --protocol=socket -uroot -p"${MYSQL_ROOT_PASSWORD}" <<SQL
GRANT ALL PRIVILEGES ON productdb.* TO '${MYSQL_USER}'@'%';
GRANT ALL PRIVILEGES ON userdb.* TO '${MYSQL_USER}'@'%';
GRANT ALL PRIVILEGES ON orderdb.* TO '${MYSQL_USER}'@'%';
GRANT ALL PRIVILEGES ON paymentdb.* TO '${MYSQL_USER}'@'%';
SQL
