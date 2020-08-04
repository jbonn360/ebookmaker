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
		  acceptedFiles: '.pdf',
		  addRemoveLinks: false,
		  size: 200,
		  //previewTemplate: previewTemplate,
		  previewTemplate: document.getElementById('template-preview').innerHTML,
		  autoQueue: false, // Make sure the files aren't queued until manually added
		  previewsContainer: "#dropBox", // Define the container to display the previews
		  clickable: true, // Define the element that should be used as click trigger to select files.
		 // clickable: "#dropButton",
	});
	
	dropBox.on("addedfile", function(file) {
			$("#message").hide();
			//$("#template-preview").show();
			//previewNode.show();
		
		  // Hookup the start button
		  //file.previewElement.querySelector(".start").onclick = function() { myDropzone.enqueueFile(file); };
	});
	
	dropBox.on("removedfile", function(file) {
		$("#message").show();
		//$("#template-preview").();
});
})



/*options.dropBox= {
	url: '/upload',
    paramName: "file",
    autoProcessQueue: true,
    uploadMultiple: false,
    thumbnailWidth: 100,
    maxFilesize: 2,
    acceptedFiles: '.pdf',
    addRemoveLinks: true,
    size: 200,
    previewTemplate: document.querySelector("#test"),
    init: function() {        
    	var dialog = $("#dialog");
    	var dropzone = this;
    	var fileName = null;
    	
        this.on("success", function(file, xhr, formData) {     	
        	var responseData = formData.target;     

        	// if file has been uploaded successfully
        	if(responseData.status == 201){        		
        		//this.blur();        		
        		// show workbench options
        		/*dialog.appendTo('body').modal({
        			escapeClose : true,
        			clickClose : false,
        			showClose : true,
        			fadeDuration: 100,
        		});
        		
        		// get the file name into the form to be submitted
        		var responseBody = JSON.parse(responseData.response);     
        		fileName = responseBody.fileName;
        		dialog.find("#fileName").val(fileName);*/ /*
        	}
        });

        dialog.on($.modal.BEFORE_CLOSE, function(event, modal) {
        	dropzone.removeAllFiles(true);
        	
        	if(fileName !== null){
        		$.post("/remove", { 'fileName' : fileName });
        	}        	
	    });
    }
};    */  
