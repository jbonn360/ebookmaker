$(function() {
	// // ------------------------------------------------ INIT VARIABLES -----------------------------------------------------------------
	const DEBUG = true;
	const DEVICE = "kindle";
	const ASPECT_RATIO = getAspectRatio(DEVICE);
	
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
	
	// holds data about all transformations done to each page
	const WORKSPACE_DATA = initWorkspaceData();

	// the currently selected page number
	var currentPageNumber = 0;
	
	// current page data (position, size, image, etc...)
	// (we may be able to get rid of this and store in pageImageContainer) <-------------
	var currentPage = loadCurrentPage();
	
	// konva image object that will be added to layer (adds image to layer)
	var pageImageContainer = null;
	
	const anchorLayer = initAnchorLayer();		// top most layer - anchors here
	const pageLayer = initPageLayer();			// back layer - page image here
	const viewportLayer = initViewPortLayer();	// middle layer - view port overlay here
	
	// add all layers to the stage
	addLayers();
	
	const transformer = initTransformer();

	initScrollBar();
	
	pageLayer.draw();
	anchorLayer.draw();
	
	// add current page image to layer (draws layer)
	//reloadCurrentPageImage();	
	
	// ------------------------------------------------- EVENT BINDING -----------------------------------------------------------
	
	window.onresize = resizeStage;
	pageImageContainer.on('dragmove rotationChange scaleXChange scaleYChange', updatePageLayer);
	
	// --------------------------------------------------- INIT FUNCTIONS --------------------------------------------------------------
	
	function updatePageLayer(){
		const pageClone = pageLayer.findOne('#page');	
		
		pageClone.position(pageImageContainer.position());		
		pageClone.rotation(pageImageContainer.rotation());
		pageClone.skew(pageImageContainer.skew());
		pageClone.scale(pageImageContainer.scale());
		
		pageLayer.draw();
	}
	
	function initPageLayer(){
		// 'hitGraphEnabled: false' disables all events on this layer
		var layer = anchorLayer.clone({ hitGraphEnabled: false });
		
		const pageClone = layer.getChildren()[0];
		
		pageClone.opacity(1);
		
		stage.add(layer);		
		
		return layer;
	}
	
	function initStage(){
		// init the workbench
		var result = new Konva.Stage({
			height: parentContainer.height(),
			width: parentContainer.width(),
			container: "konvaContainer",
		});
		
		return result;
	}
	
	function initAnchorLayer(){
		pageImageContainer = initPageImageContainer();	
		
		var layer = new Konva.Layer();					
		layer.add(pageImageContainer);
		
		return layer;
	}
	
	function initViewPortLayer(){
		var vpLayer = new Konva.Layer({
			opacity: 0.8,
			hitGraphEnabled: false, // disable all events on viewport layer (not needed rn but maybe later)			
		});	
		
		const vpColor = '#122D42';
		
		const vpHeight = (90/100) * stage.height();
		const vpWidth = vpHeight / ASPECT_RATIO;			
		
		const vpBorderWidth = (stage.width() - vpWidth) / 2;
		const vpBorderHeight = (stage.height() - vpHeight) / 2;
		
		var viewPortOverlay = createViewPortOverlay(vpColor, vpHeight, vpWidth, vpBorderWidth, vpBorderHeight);
		
		vpLayer.add(viewPortOverlay);
		
		return vpLayer;
	}
	
	function createViewPortOverlay(vpColor, vpHeight, vpWidth, vpBorderWidth, vpBorderHeight){
		// amount of extra space allowed on the outside to cover any imperfections in the overlay
		var padding = 5;		
		
		var outNW = { x: 0 - padding, y: 0 - padding};
		var outSW = { x: 0 - padding, y: stage.height() + padding};
		var outSE = { x: stage.width() + padding, y: stage.height() + padding};
		var outNE = { x: stage.width() + padding, y: 0 - padding};
		
		var inNW = { x: vpBorderWidth, y: vpBorderHeight};
		var inSW = { x: vpBorderWidth, y: vpBorderHeight + vpHeight};
		var inSE = { x: vpBorderWidth + vpWidth, y: vpBorderHeight + vpHeight};
		var inNE = { x: vpBorderWidth + vpWidth, y: vpBorderHeight};
		
		var result = new Konva.Line({
			x: 0,
			y: 0,
			points: [
				outNW.x, outNW.y, 
				outSW.x, outSW.y, 
				outSE.x, outSE.y, 
				outNE.x, outNE.y, 
				outNW.x, outNW.y, 
				inNW.x, inNW.y, 
				inNE.x, inNE.y, 
				inSE.x, inSE.y, 
				inSW.x, inSW.y, 
				inNW.x, inNW.y
			],
			closed: true,
			fill: vpColor,
		});
		
		return result;
	}
	
	function addLayers(){
		// order is important
		stage.add(pageLayer);
		stage.add(viewportLayer);
		stage.add(anchorLayer);		
	}
	
	function initTransformer(){
		var transformer = new Konva.Transformer({
			anchorFill: '#08f4fc',
			anchorStroke: '#08f4fc',
			borderStrokeWidth: 2,
			borderStroke: '#08f4fc',
			borderDash: [4],
			padding: 1,
		});
		
		transformer.nodes([pageImageContainer]);
		
		pageLayer.add(transformer);	
		anchorLayer.add(transformer);	
		
		return transformer;
	}
	
	function initPageImageContainer(){
		var konvaImage = new Konva.Image({
			id: "page",
			draggable: true,
			opacity: 0, // set opacity to 0 as we don't want this (front) page showing
			x: currentPage.x,
			y: currentPage.y,
			width: currentPage.width,
			height: currentPage.height,
			image: currentPage.image,
		});	
		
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
		var result = [];

		for (var i = 0; i < pageImageData.length; i++) {
			result[i] = {
				x : startX,
				y : startY,
				width : -1,
				height : startHeight,
				rotation : 0,
				image : new Image(),
			};

			// assign page image source and dimensions using the natural aspect
			// ratio of the image
			result[i].image.src = pageImageData[i];
			result[i].image.height = startHeight;
			
			naturalAspectRatio = result[i].image.naturalHeight
					/ result[i].image.naturalWidth;
			
			result[i].width = result[i].image.width = result[i].height
					/ naturalAspectRatio;
		}
		
		return result;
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
		
		pageLayer.draw();
		anchorLayer.draw();
	}
});