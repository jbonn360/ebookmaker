$(function() {
	// used to bypass the problem wherein the message div was blocking the click
	// event for dropBox div.
	// couldn't disable its pointer events as that would make the button hover
	// event not trigger
	$("#message").on("click", function(e) {
		$("#dropBox").trigger("click");
	});
})

function selectCard(id) {
	var cardSelector = "#" + id;

	$(".radioSelected").hide();
	// $(".optionsCard").css("border-width", "2px");

	$(cardSelector + " .radioSelected").show();
	// $(cardSelector).css("border-width", "3px");
}

function uploadFile() {
	var btnGoWorkbench = $("#dropBox #btnGoWorkbench");
	btnGoWorkbench.css("pointer-events", "none");
	btnGoWorkbench.css("cursor", "default");

	var progressBar = $("#dropBox #btnGoWorkbench #bgColourActive");
	progressBar.removeClass("hoverResponsive");
	progressBar.addClass("loading");
	progressBar.css("width", 0);

	var dropZoneObj = Dropzone.forElement("#dropBox");
	dropZoneObj.processQueue();
}

function addNewsLetterContact(){
	var email = $("#txtNewsLetterEmail").val();
	
	console.log(email);
	
	$.post('/subscribe', {email: email}, function(data){
			if(data == true){
				console.log('Subscription Added!');
			} else{
				console.log(data);
			}			
	}, 'json');
}