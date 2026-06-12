:: 删除旧数据库
mysql -u root -p -e "DROP DATABASE IF EXISTS campus_delivery;"

:: 创建新数据库
mysql -u root -p -e "CREATE DATABASE campus_delivery CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
