#scp "$PWD"'/../target/ebookmaker-0.0.1-SNAPSHOT.jar' root@139.162.160.80:/home

MD5_LOC=$(md5sum './../target/ebookmaker-0.0.1-SNAPSHOT.jar' | awk '{ print $1 }')

echo $MD5_LOC

MD5_REM=$(ssh root@139.162.160.80 'md5sum /home/ebookmaker-0.0.1-SNAPSHOT.jar')
MD5_REM=$($MD5_REM | awk '{ print $1 }')

echo $MD5_REM

while[[$MD5_REM!=$MD5_LOC]]
	do
		echo 'upload in progress...'
		echo $MD5_REM
		echo $MD5_LOC
		sleep 5s
		MD5_REM=$(ssh root@139.162.160.80 'md5sum /home/ebookmaker-0.0.1-SNAPSHOT.jar | awk \'{ print $1 }\'')
	done

echo 'upload complete, restarting service...'
ssh root@139.162.160.80 'sh ebookmaker_service_restart.sh'
echo 'deployment successful!'
sleep 5s