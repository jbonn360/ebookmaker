$(function(){	
	// used to bypass the problem wherein the message div was blocking the click event for dropBox div.
	// couldn't disable its pointer events as that would make the button hover event not trigger
	$("#message").on("click", function(e){
		$("#dropBox").trigger("click");
	});
	
	$("#previewSelect").change(function() {
		var previewMode = $("#previewSelect").val();
		var individualPagesScrollContainer  = $("#pagesImages");
		var overlaidImagePreview = $("#overlaidPages");
		
		if(previewMode === "Overlay"){
			individualPagesScrollContainer.hide();
			overlaidImagePreview.show();
		}else if (previewMode === "Scroll"){
			individualPagesScrollContainer.show();
			overlaidImagePreview.hide();
		}
	});
})

function selectCard(id){
	var cardSelector = "#" + id;
	
	$(".radioSelected").hide();
	//$(".optionsCard").css("border-width", "2px");
	
	$(cardSelector + " .radioSelected").show();
	//$(cardSelector).css("border-width", "3px");
}

function uploadFile(){	
	var dropZoneObj = Dropzone.forElement("#dropBox");	
	dropZoneObj.processQueue();
}
