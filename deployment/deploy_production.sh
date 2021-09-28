scp './../target/ebookmaker-0.0.1-SNAPSHOT.jar' root@139.162.160.80:/home

MD5_LOC=$(md5sum './../target/ebookmaker-0.0.1-SNAPSHOT.jar' | awk '{ print $1 }')
MD5_REM=$(ssh root@139.162.160.80 'md5sum /home/ebookmaker-0.0.1-SNAPSHOT.jar' | awk '{ print $1 }')

echo -e "\nLocal MD5SUM is: $MD5_LOC"
echo -e "Remote MD5SUM is: $MD5_REM"

if [[ "$MD5_REM" != "$MD5_LOC" ]]
then
	echo 
fi

while [[ "$MD5_REM" != "$MD5_LOC" ]]
	do
		echo 'Upload in progress...'		
		sleep 5s
		MD5_REM=$(ssh root@139.162.160.80 'md5sum /home/ebookmaker-0.0.1-SNAPSHOT.jar' | awk '{ print $1 }')
	done

echo -e '\nUpload complete, restarting service...'
ssh root@139.162.160.80 'sh /home/ebookmaker_service_restart.sh'
echo -e '\nDeployment successful!!1'
sleep 5s