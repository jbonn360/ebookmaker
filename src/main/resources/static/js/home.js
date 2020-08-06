$(function(){	
	// used to bypass the problem wherein the message div was blocking the click event for dropBox div.
	// couldn't disable its pointer events as that would make the button hover event not trigger
	$("#message").on("click", function(e){
		$("#dropBox").trigger("click");
	})
})