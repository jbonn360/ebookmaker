$(function() {
	// // ------------------------------------------------ INIT -----------------------------------------------------------------
	const DEBUG = true;
	const DEVICE = "kindle";
	const ASPECT_RATIO = getAspectRatio(DEVICE);
	
	// holds data about all transformations done to each page
	const WORKSPACE_DATA = [];
	
	// page spawn properties	
	var startProps = {
		height: 200, //(90/100) * BASE_CANVAS_HEIGHT,
		x: 200, // (BASE_CANVAS_WIDTH / 2) - ((startHeight / ASPECT_RATIO) /2),
		y: 200, // (BASE_CANVAS_HEIGHT / 2) - (startHeight / 2),
	}
	
	initWorkspaceData();
	
	// --------------------------------------------------- INIT END --------------------------------------------------------------
	
	// init the workbench
	const STAGE = new Konva.Stage({
		height: 600,
		width: 600,
		container: "workspace",
	});
	
	const LAYER = new Konva.Layer();
	STAGE.add(LAYER);
	
	var currentPage = new Konva.Image.fromURL("./img/download.jpeg", function(image){
		image.x(100);
		image.y(100);
		image.width("480");
		image.height("360");
		image.draggable(true);
		LAYER.add(image);
		LAYER.draw();
	});
	
	var tr = new Konva.Transformer();
	LAYER.add(tr);
	
    tr.nodes([currentPage]);
    LAYER.draw();
    
	
//	LAYER.add(currentPage);
//	LAYER.draw();
	
	// populates workspace data with initial values
	function initWorkspaceData() {
		var naturalAspectRatio = -1;

		for (var i = 0; i < pageImageData.length; i++) {
			WORKSPACE_DATA[i] = {
				x : startProps.x,
				y : startProps.y,
				width : -1,
				height : startProps.height,
				rotation : 0,
				image : new Image(),
				isDragging : false
			};

			// assign page image source and dimensions using the natural aspect
			// ratio of the image
			WORKSPACE_DATA[i].image.src = pageImageData[i];
			WORKSPACE_DATA[i].image.height = startProps.height;
			
			naturalAspectRatio = WORKSPACE_DATA[i].image.naturalHeight
					/ WORKSPACE_DATA[i].image.naturalWidth;
			
			WORKSPACE_DATA[i].width = WORKSPACE_DATA[i].image.width = WORKSPACE_DATA[i].height
					/ naturalAspectRatio;
		}
	}
	
	// viewport & device related methods
	function getAspectRatio(device){
		var aspectRatio = 1;
		
		if (device == "kindle") {
			aspectRatio = 1.35074626866;
		}
		
		return aspectRatio;
	}
});