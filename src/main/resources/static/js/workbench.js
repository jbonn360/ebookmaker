$(function() {
	// // ------------------------------------------------ INIT VARIABLES -----------------------------------------------------------------
	const DEBUG = true;
	const DEVICE = "kindle";
	const ASPECT_RATIO = getAspectRatio(DEVICE);
	
	// holds data about all transformations done to each page
	const WORKSPACE_DATA = [];
	
	// containers of the stage(canvas)
	const container = $('#konvaContainer');
	const parentContainer = container.parent();
	
	// konva stage
	const stage = initStage();
	
	// the start width & height of the stage. will be used as absolute values
	const BASE_STAGE_WIDTH = stage.width();
	const BASE_STAGE_HEIGHT = stage.height();
	
	// page spawn properties	
	var startHeight = (70/100) * BASE_STAGE_HEIGHT;
	var startX = (BASE_STAGE_WIDTH / 2) - ((startHeight / ASPECT_RATIO) / 2);
	var startY = (BASE_STAGE_HEIGHT / 2) - (startHeight / 2);

	// the currently selected page number
	var currentPageNumber = 0;
	
	// layer on which page is drawn
	const layer = initLayer();	
	const transformer = initTransformer();
	
	initWorkspaceData();
	initScrollBar();
	
	// current page data (position, size, image, etc...)
	// (we may be able to get rid of this and store in pageImageContainer) <-------------
	var currentPage = loadCurrentPage();
	
	// konva image object that will be added to layer (adds image to layer)
	var pageImageContainer = initPageImageContainer();
	
	// add current page image to layer (draws layer)
	reloadCurrentPageImage();	
	
	// ------------------------------------------------- EVENT BINDING -----------------------------------------------------------
	
	window.onresize = resizeStage;
	
	// --------------------------------------------------- INIT FUNCTIONS --------------------------------------------------------------
	
	function initStage(){
		// init the workbench
		var result = new Konva.Stage({
			height: parentContainer.height(),
			width: parentContainer.width(),
			container: "konvaContainer",
		});
		
		return result;
	}
	
	function initLayer(){
		var layer = new Konva.Layer();
		
		stage.add(layer);
		
		return layer;
	}
	
	function initTransformer(){
		var transformer = new Konva.Transformer({
			anchorFill: '#08f4fc',
			anchorStroke: '#08f4fc',
			borderStrokeWidth: 3,
			borderStroke: '#08f4fc',
			borderDash: [4],
			padding: 1,
		});
		
		layer.add(transformer);	
		
		return transformer;
	}
	
	function initPageImageContainer(){
		var konvaImage = new Konva.Image({
			draggable: true,
		});
		
		transformer.nodes([konvaImage]);
		
		konvaImage.on('mouseenter', function(){
			stage.container().style.cursor = 'move';
		});
		
		konvaImage.on('mouseleave', function(){
			stage.container().style.cursor = 'default';
		});
		
		konvaImage.on('mouseup touchend', function(){
			WORKSPACE_DATA[currentPageNumber].x = konvaImage.x();
			WORKSPACE_DATA[currentPageNumber].y = konvaImage.y();
		});
		
		layer.add(konvaImage);
		
		return konvaImage;
	}
	
	function initScrollBar() {
		const selectedPageBGColor = "#F78536"; // save color as SAVE CTA button

		$("#page0").parent().css("background-color", selectedPageBGColor);

		$("#scroll .scrollPageContainer").click(function() {
			// switching to the new page
			$("#scroll .scrollPageContainer").css("background-color",
					"transparent");
			$(this).css("background-color", selectedPageBGColor);
			
			var id = $(this).find('img').attr('id');
			
			currentPageNumber = id.replace('page', '');			
			currentPage = loadCurrentPage();
			reloadCurrentPageImage();
		});
	}
	
	// populates workspace data with initial values
	function initWorkspaceData() {
		var naturalAspectRatio = -1;

		for (var i = 0; i < pageImageData.length; i++) {
			WORKSPACE_DATA[i] = {
				x : startX,
				y : startY,
				width : -1,
				height : startHeight,
				rotation : 0,
				image : new Image(),
			};

			// assign page image source and dimensions using the natural aspect
			// ratio of the image
			WORKSPACE_DATA[i].image.src = pageImageData[i];
			WORKSPACE_DATA[i].image.height = startHeight;
			
			naturalAspectRatio = WORKSPACE_DATA[i].image.naturalHeight
					/ WORKSPACE_DATA[i].image.naturalWidth;
			
			WORKSPACE_DATA[i].width = WORKSPACE_DATA[i].image.width = WORKSPACE_DATA[i].height
					/ naturalAspectRatio;
		}
	}
	
	// -----------------------------------------------------------------------------------------------------------------------------
	
	// viewport & device related methods
	function getAspectRatio(device){
		var aspectRatio = 1;
		
		if (device == "kindle") {
			aspectRatio = 1.35074626866;
		}
		
		return aspectRatio;
	}
	
    function resizeStage() {
        // now we need to fit stage into parent
        var containerHeight = parentContainer.height();
        var containerWidth = parentContainer.width();
        
        // detect height change
        if(containerHeight !== stage.height){
        	
        }
        // detect width change
        else if (containerWidth !== stage.width){
        	
        }
        
        // to do this we need to scale the stage
        var scaleY = containerHeight / BASE_STAGE_HEIGHT;
        var scaleX = containerWidth / BASE_STAGE_WIDTH;

        stage.width(BASE_STAGE_WIDTH * scaleX);
        stage.height(BASE_STAGE_HEIGHT * scaleY);
        stage.scale({ y: scaleY, x: scaleX });
        stage.draw();
    }
	
    // load page data
	function loadCurrentPage(){
		var currentPageRaw = WORKSPACE_DATA[currentPageNumber];
		
		var result = {
	          x: currentPageRaw.x,
	          y: currentPageRaw.y,
	          image: currentPageRaw.image,
	          width: currentPageRaw.width,
	          height: currentPageRaw.height
		};
		
		return result;		
	}
	
	// add current page image to layer
	function reloadCurrentPageImage(){
		pageImageContainer.x(currentPage.x);
		pageImageContainer.y(currentPage.y);
		pageImageContainer.image(currentPage.image);
		pageImageContainer.width(currentPage.width);
		pageImageContainer.height(currentPage.height);
		
		layer.draw();
	}
});