Dropzone.autoDiscover = false;
$(function() {
	var previewNode = $("#template");

	var previewTemplate = previewNode.parent().html();

	var previewNode2 = $("#previews");

	var dropBoxElement = document.querySelector("#dropBox");

	var dropBox = new Dropzone(dropBoxElement, { // Make the whole body a dropzone
		url: "/upload", // Set the url
		paramName: "file",
		autoProcessQueue: false,
		uploadMultiple: false,
		thumbnailWidth: 100,
		maxFilesize: getMaxFileUploadSize(),
		timeout: 120000, // Increase upload timeout to 2mins from 30s
		acceptedFiles: 'application/pdf',
		addRemoveLinks: false,
		previewTemplate: document.getElementById('template-preview').innerHTML,
		autoQueue: true, // Make sure the files aren't queued until manually added
		previewsContainer: "#dropBox", // Define the container to display the previews
		clickable: true, // Define the element that should be used as click trigger to select files.
	});

	dropBox.on("addedfile", function(file) {
		var fileExtensions = ['application/pdf'];

		if (dropBox.files.length <= 1) {
			if ($.inArray(file.type, fileExtensions) == -1) {
				dropBox.removeFile(file);
				$("#errorMessage").text("Sorry, only books in .pdf format are currently supported.");
			} else {
				$("#errorMessage").text("");
				$("#message").hide();
				/*$("#message").css("visibility", "hidden");*/
			}
		} else {
			dropBox.removeFile(file);
		}
	});

	dropBox.on("removedfile", function(file) {
		if (dropBox.files.length < 1) {
			$("#message").show();
			/*$("#message").css("visibility", "visible");*/
		}
	});

	dropBox.on('sending', function(file, xhr, formData) {
		var presetOptionsCardRadioSelected = $("#presetOptionsCard .customRadio .radioSelected");
		var deviceId = -1;
		var width = -1;
		var height = -1;

		if (presetOptionsCardRadioSelected.is(":visible")) {
			// preset selected
			deviceId = $("#device").val();
		} else {
			// custom selected			
			width = $(".dimensions #width").val();
			height = $(".dimensions #height").val();
		}

		formData.append("deviceId", deviceId);
		formData.append("width", width);
		formData.append("height", height);
	});

	dropBox.on("success", function(file, response) {
		window.location.replace(response.callback);
	});

	dropBox.on("uploadprogress", function(file, progress, bytesSent) {
		var progressBar = $("#dropBox #btnGoWorkbench #bgColourActive");
		progressBar.css("width", progress + "%");

		if (progress === 100) {
			progressBar.removeClass("loading");
		}
	});

	function getMaxFileUploadSize() {
		var unit = maxFileUploadSize.substring(maxFileUploadSize.length - 2, maxFileUploadSize.length);
		var result = 500;

		switch (unit.toLowerCase()) {
			case 'kb':
				result = parseInt(maxFileUploadSize.substring(0, maxFileUploadSize.length - 2));
				result /= 1000;
				break;
			case 'mb':
				result = parseInt(maxFileUploadSize.substring(0, maxFileUploadSize.length - 2));
				break;
			case 'gb':
				result = parseInt(maxFileUploadSize.substring(0, maxFileUploadSize.length - 2));
				result *= 1000;
				break;
			default:
				result = 500;
		}

		return result;
	}

});
