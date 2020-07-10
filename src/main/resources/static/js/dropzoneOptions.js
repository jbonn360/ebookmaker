Dropzone.options.myDropzone= {
    url: '/upload',
    paramName: "file",
    autoProcessQueue: true,
    uploadMultiple: false,
    thumbnailWidth: 100,
    maxFiles: 1,
    //maxFilesize: 1,
    //acceptedFiles: 'image/*',
    addRemoveLinks: true,
    init: function() {        
        this.on("success", function(file, data) {
        	//console.log(file);
        	//console.log(xhr);
        	//console.log(formData);  
        	
        	if(file.status == "success"){
        		// show workbench options
        		//this.blur();
        		console.log("success!");
        		$("#ex1").appendTo('body').modal();
        	}
        });
    }
}