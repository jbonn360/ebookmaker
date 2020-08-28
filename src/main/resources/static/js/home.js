$(function(){	
	// used to bypass the problem wherein the message div was blocking the click event for dropBox div.
	// couldn't disable its pointer events as that would make the button hover event not trigger
	$("#message").on("click", function(e){
		$("#dropBox").trigger("click");
	});
})

function selectCard(id){
	var cardSelector = "#" + id;
	
	$(".radioSelected").hide();
	//$(".optionsCard").css("border-width", "2px");
	
	$(cardSelector + " .radioSelected").show();
	//$(cardSelector).css("border-width", "3px");
}

function goToWorkbench(){
	var presetOptionsCardRadioSelected = $("#presetOptionsCard .customRadio .radioSelected");
	var fileName = $("#fileName").val();		
	var url = "/workbench?fileName=" + fileName;
	
	console.log($("#fileName"));
	
	console.log("2");
	
	if(presetOptionsCardRadioSelected.is(":visible")){
		// preset selected
		var deviceId = $("#device").val();
		url += "&device=" + deviceId;
	}else{
		// custom selected					
		var width = $("#dimensions #width").val();
		var height = $("#dimensions #height").val();			
		url += "&device=custom&width=" + width + "&height=" + height;
	}
	
	console.log("1");
	
    window.location.href = url; 
}