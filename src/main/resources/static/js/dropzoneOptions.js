Dropzone.options.myDropzone= {
    url: '/upload',
    paramName: "file",
    autoProcessQueue: false,
    uploadMultiple: false,
    thumbnailWidth: 100,
    //parallelUploads: 5,
    maxFiles: 1,
    //maxFilesize: 1,
    //acceptedFiles: 'image/*',
    addRemoveLinks: true,
    init: function() {
        dzClosure = this; // Makes sure that 'this' is understood inside the functions below.

        // for Dropzone to process the queue (instead of default form behavior):
        document.getElementById("submit-all").addEventListener("click", function(e) {
            // Make sure that the form isn't actually being sent.
            e.preventDefault();
            e.stopPropagation();
            dzClosure.processQueue();
        });

        //send all the form data along with the files:
        this.on("sendingmultiple", function(data, xhr, formData) {
            //formData.append("firstname", jQuery("#firstname").val());
            //formData.append("lastname", jQuery("#lastname").val());
        });
        
        this.on("success", function(file, xhr, formData) {
        	console.log(file);
        	console.log(xhr);
        	console.log(formData);        	
        });
    }
}