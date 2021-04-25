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
	var txtEmail = $("#txtNewsLetterEmail");
	var email = txtEmail.val();	
	var updateCriterion = $("#newsLetterUpdateCriterion").val();
	var emailRegex = /^\b[A-Z0-9._%-]+@[A-Z0-9.-]+\.[A-Z]{2,4}\b$/i;
	
	if(!email || !emailRegex.test(email)){
		txtEmail.val("Please enter a valid email.");
		txtEmail.addClass("validationError");
	} else{
		$.post('/subscribe', {email: email, updateCriterion: updateCriterion}, function(data){
			if(data == true){
				txtEmail.val("Confirmation email sent!");
				txtEmail.addClass("validationSuccess");
			} else{
				txtEmail.val("Subscription failed.");
				txtEmail.addClass("validationError");
			}			
		}, 'json');
	}
}

function removeAnyValidationMsg(id){
	var component = $('#' + id);
	if(component.hasClass('validationError')){
		component.val('');
		component.removeClass('validationError');
	}
	
	if(component.hasClass('validationSuccess')){
		component.val('');
		component.removeClass('validationSuccess');
	}
}