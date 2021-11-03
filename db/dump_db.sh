echo -n "Please enter a username: "
read username
echo -n "Please enter a password: "
read password

mysqldump -d -u $username -p$password ebookmakerdb > ./schema.sql
mysqldump -u $username -p$password –no-create-info ebookmakerdb device > ./data.sql