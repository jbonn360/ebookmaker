Dropzone.autoDiscover = false;
$(function(){
	var previewNode = $("#template");
	//previewNode.id = "";
	
	//console.log(previewNode.parent().html());
	
	var previewTemplate = previewNode.parent().html();
	
	var previewNode2 = $("#previews");
	//previewNode.parentNode.removeChild(previewNode);
	
	//console.log(previewTemplate);
	//console.log($("#previews").html());
	
	var dropBoxElement = document.querySelector("#dropBox");
	
	var dropBox = new Dropzone(dropBoxElement, { // Make the whole body a dropzone
		  url: "/target-url", // Set the url
		  paramName: "file",
		  autoProcessQueue: true,
		  uploadMultiple: false,
		  thumbnailWidth: 100,
		  maxFilesize: 2,
		  acceptedFiles: 'application/pdf',
		  addRemoveLinks: false,
		  previewTemplate: document.getElementById('template-preview').innerHTML,
		  autoQueue: false, // Make sure the files aren't queued until manually added
		  previewsContainer: "#dropBox", // Define the container to display the previews
		  clickable: true, // Define the element that should be used as click trigger to select files.
	});
	
	dropBox.on("addedfile", function(file) {
		var fileExtensions = ['application/pdf'];
		
		console.log(dropBox.files.length);
		
		if(dropBox.files.length <= 1){
			if ($.inArray(file.type, fileExtensions) == -1) {
				dropBox.removeFile(file);
				$("#errorMessage").text("Sorry, only books in .pdf format are currently supported.");
	        }else{
	        	$("#errorMessage").text("");
	        	$("#message").hide();
	        }
		}else{
			dropBox.removeFile(file);
		}
	});
	
	dropBox.on("removedfile", function(file) {
		if(dropBox.files.length < 1){
			$("#message").show();
		}
	});
});
