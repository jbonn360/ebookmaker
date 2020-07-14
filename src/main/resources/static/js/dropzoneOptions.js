Dropzone.options.dropBox= {
	url: '/upload',
    paramName: "file",
    autoProcessQueue: true,
    uploadMultiple: false,
    thumbnailWidth: 100,
    maxFilesize: 2,
    acceptedFiles: '.pdf',
    addRemoveLinks: true,
    size: 200,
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
        		dialog.appendTo('body').modal({
        			escapeClose : true,
        			clickClose : false,
        			showClose : true,
        			fadeDuration: 100,
        		});
        		
        		// get the file name into the form to be submitted
        		var responseBody = JSON.parse(responseData.response);     
        		fileName = responseBody.fileName;
        		dialog.find("#fileName").val(fileName);
        	}
        });

        dialog.on($.modal.BEFORE_CLOSE, function(event, modal) {
        	dropzone.removeAllFiles(true);
        	
        	if(fileName !== null){
        		$.post("/remove", { 'fileName' : fileName });
        	}        	
	    });
    }
};        