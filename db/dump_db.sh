echo -n "Please enter a username: "
read username
echo -n "Please enter a password: "
read password

mysqldump -d --add-drop-database -u $username -p$password ebookmakerdb --ignore-table=ebookmakerdb.hibernate_sequence | sed -e 's/DEFINER[ ]*=[ ]*[^*]*\*/\*/' > ./dump/schema.sql
mysqldump -t -u $username -p$password ebookmakerdb device_model device_standard workbench_mode > ./dump/data.sql