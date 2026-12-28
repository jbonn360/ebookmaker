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
		txtEmail.val("Invalid email");
		txtEmail.addClass("validationError");
	} else{
		$.post('/subscribe', {email: email, updateCriterion: updateCriterion}, function(data){
			if(data == true){
				txtEmail.val("Confirmation email sent!");
				txtEmail.addClass("validationSuccess");
			} else{
				txtEmail.val("Subscription failed");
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

$(function() {
    var workflowLink = document.querySelector('.site-header nav a[href$="#workflowContainer"]');
    var workflow = document.getElementById("workflowContainer");
    if (!workflowLink || !workflow) return;

    function showWorkflow() {
        var reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
        workflow.scrollIntoView({
            behavior: reducedMotion ? "auto" : "smooth",
            block: workflow.offsetHeight > window.innerHeight ? "start" : "center"
        });
    }

    workflowLink.addEventListener("click", function(event) {
        if (event.button !== 0 || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) return;
        event.preventDefault();
        if (window.location.hash !== "#workflowContainer") {
            window.history.pushState(null, "", "#workflowContainer");
        }
        showWorkflow();
    });

    var featuresLink = document.querySelector('.site-header nav a[href$="#promoContainer"]');
    var features = document.getElementById("promoContainer");

    if (featuresLink && features) {
        featuresLink.addEventListener("click", function(event) {
            if (event.button !== 0 || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) return;
            event.preventDefault();
            if (window.location.hash !== "#promoContainer") {
                window.history.pushState(null, "", "#promoContainer");
            }
            var reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
            features.scrollIntoView({
                behavior: reducedMotion ? "auto" : "smooth",
                block: "start"
            });
        });
    }

    if (window.location.hash === "#workflowContainer") {
        window.addEventListener("load", showWorkflow);
    }
});
