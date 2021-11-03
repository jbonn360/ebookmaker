echo -n "Please enter a username: "
read username
echo -n "Please enter a password: "
read password

mysqldump -d -u $username -p$password ebookmakerdb > ./schema.sql
mysqldump -t -u $username -p$password ebookmakerdb device_standard > ./data.sql