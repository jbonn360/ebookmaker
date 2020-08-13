$(function(){	
	// used to bypass the problem wherein the message div was blocking the click event for dropBox div.
	// couldn't disable its pointer events as that would make the button hover event not trigger
	$("#message").on("click", function(e){
		$("#dropBox").trigger("click");
	});
	
	$(".optionsCard").on("click", function(e){
		$(".optionsCard #customRadio .radioSelected").hide();
		console.log(e.target);
	});
	
	$("#workbenchOptions").on("click", function(e){
		console.log("haha element go click!");
	});
	
	/*$("#dropBox").on("click", function(e){
		$(".optionsCard").on("click", function(e){
			$(".optionsCard #customRadio .radioSelected").hide();
			console.log(e.target);
		});
	});*/
	
	$(".dropBoxButton").on("click", function(e){
		console.log("haha button go click!");
	});
})

function selectCard(){
	console.log("haha selectCard() go haha!");
}