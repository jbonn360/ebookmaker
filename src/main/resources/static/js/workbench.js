$(function() {
	// // ------------------------------------------------ INIT VARIABLES -----------------------------------------------------------------
	const DEBUG = true;
	const DEVICE = "kindle";
	const ASPECT_RATIO = getAspectRatio(DEVICE);
	
	// containers of the stage(canvas)
	const container = $('#konvaContainer');
	const parentContainer = container.parent();
	
	const anchorLayerSelector = '#anchorLayer';
	const viewPortLayerSelector = '#viewPortLayer';
	const pageLayerSelector = '#pageLayer';
	const transformerSelector = '#transformer';
	
	// konva stage
	const stage = initStage();
	
	// the start width & height of the stage. will be used as absolute values
	const BASE_STAGE_WIDTH = stage.width();
	const BASE_STAGE_HEIGHT = stage.height();
	
	// page spawn properties	
	var startHeight = (72/100) * BASE_STAGE_HEIGHT;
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
	
	initAnchorLayer();		// top most layer - anchors here
	initPageLayer();			// back layer - page image here
	initViewPortLayer();	// middle layer - view port overlay here
	initTransformer();
	
	setLayersZIndex();
	
	initScrollBar();
	initZoomControls();
	
	stage.findOne(pageLayerSelector).draw();
	stage.findOne(anchorLayerSelector).draw();
	
	// ------------------------------------------------- EVENT BINDING -----------------------------------------------------------
	
	// windows resize
	window.onresize = resizeStage;
	
	// book page transformations (keep the page image preview at the back in sync with the 
	// actual, invisible placeholder on the front)
	pageImageContainer.on('dragmove rotationChange scaleXChange scaleYChange', updatePagePreviewImage);
	
	// TEST - REMOVE ME
	stage.on('click', function(e) {
		//console.log(e.evt.clientX + ', ' + e.evt.clientY);
		//console.log(stage);
		//console.log(stage.getPointerPosition());
		
		//console.log(parentContainer.height());
		
//		stage.findOne(viewPortLayerSelector).add(new Konva.Rect({
//			x: stage.getPointerPosition().x,
//			y: stage.getPointerPosition().y, 
//			width: 5,
//			height: 5,
//			fill: 'pink',
//		}));
//		
//		stage.draw();
	});
	
	// --------------------------------------------------- KONVA INIT --------------------------------------------------------------
	
	function initStage(){
		// init the stage inside the parent canvas
		var result = new Konva.Stage({
			height: parentContainer.height(),
			width: parentContainer.width(),
			container: "konvaContainer",
		});
		
		return result;
	}
	
	function initAnchorLayer(){
		pageImageContainer = initPageImageContainer();	
		
		var layer = new Konva.Layer({
			id: anchorLayerSelector.slice(1),
		});					
		layer.add(pageImageContainer);
		
		stage.add(layer);
	}
	
	function initViewPortLayer(){
		var vpLayer = new Konva.Layer({
			id: viewPortLayerSelector.slice(1),
			opacity: 1,
			hitGraphEnabled: false, // disable all events on viewport layer (not needed rn but maybe later)			
		});	
		
		var viewPortOverlay = constructViewPortOverlay();
		
		vpLayer.add(viewPortOverlay.overlayArea);
		vpLayer.add(viewPortOverlay.cropRect);
		
		stage.add(vpLayer);	
	}
	
	function initPageLayer(){
		// 'hitGraphEnabled: false' disables all events on this layer
		var pageLayer = stage.findOne(anchorLayerSelector).clone({ hitGraphEnabled: false });
		pageLayer.id(pageLayerSelector.slice(1));
		
		const pageClone = pageLayer.getChildren()[0];
		
		pageClone.opacity(1);
		
		stage.add(pageLayer);	
	}
	
	// set the depth order of the layers
	function setLayersZIndex(){
		stage.findOne(pageLayerSelector).zIndex(0);
		stage.findOne(viewPortLayerSelector).zIndex(1);
		stage.findOne(anchorLayerSelector).zIndex(2);
	}
	
	function initTransformer(){
		var transformer = new Konva.Transformer({
			id: transformerSelector.slice(1),
			anchorFill: '#08f4fc',
			anchorStroke: '#08f4fc',
			borderStrokeWidth: 1,
			borderStroke: '#08f4fc',
//			borderDash: [4],
			padding: 1,
			nodes: [pageImageContainer],
			rotateAnchorOffset: (stage.height() / 10),
			
		});
		
		//stage.findOne(pageLayerSelector).add(transformer);	
		stage.findOne(anchorLayerSelector).add(transformer);	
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
			rotation: currentPage.rotation,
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
		
		konvaImage.on('rotationChange', function(){
			WORKSPACE_DATA[currentPageNumber].x = konvaImage.x();
			WORKSPACE_DATA[currentPageNumber].y = konvaImage.y();
			WORKSPACE_DATA[currentPageNumber].rotation = konvaImage.rotation();
		});
		
		return konvaImage;
	}
	
	// --------------------------------------------------- JS INIT --------------------------------------------------------------
	
	function initScrollBar() {
		const selectedPageBGColor = "#F78536"; // save color as SAVE CTA button

		$("#page0").parent().css("background-color", selectedPageBGColor);

		$("#scroll .scrollPageContainer").click(function() {
			//highlighting the newly selected page in the scroll bar
			$("#scroll .scrollPageContainer").css("background-color",
					"transparent");
			$(this).css("background-color", selectedPageBGColor);
			
			// switching to the new page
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
	
	// initialise the 2 zoom buttons at the bottom left
	function initZoomControls() {		
		$("#btnZoomIn").click(function() {
			zoom(true);
		});

		$("#btnZoomOut").click(function() {
			zoom(false);
		});
		
		stage.on('wheel', (e) => {
			e.evt.preventDefault();
			
			var zoomMode = e.evt.deltaY > 0 ? false : true;
			zoom(zoomMode);
		});
	}

	// ----------------------------------------- UPDATE FUNCTIONS ------------------------------------------------------------------
	
    function resizeStage() {     	
    	// these 2 lines refresh the parent container size thoroughly as a bug is present wherein
    	// the parent container size (especially height) evaluates to a number 
    	// slightly less than the actual amount when the browser page is resized to a certain amount. 
    	// when stage.width(x)/.height(x) is called beforehand it seems to evaluate correctly.
        stage.width(1);
        stage.height(1);
        
        // fit stage into parent of the koonva container div
        var containerHeight = parentContainer.height();
        var containerWidth = parentContainer.width();
        
        stage.width(containerWidth);
        stage.height(containerHeight);
        
        // keep the whole stage centered even when it is zoomed in/out
        stage.x((containerWidth - (stage.width() * stage.scaleX())) / 2);
        stage.y((containerHeight - (stage.height() * stage.scaleY())) / 2);
        
        var scaleY = containerHeight / BASE_STAGE_HEIGHT;               
        var scaleX = containerWidth / BASE_STAGE_WIDTH;
        
		// update the page preview to match new dimensions
        var anchorLayer = stage.findOne(anchorLayerSelector);        
        anchorLayer.scaleY(scaleY);
        anchorLayer.scaleX(scaleY);
        
        const yScaledAnchorLayerWidth = BASE_STAGE_WIDTH * scaleY;
        const xScaledAnchorLayerWidth = BASE_STAGE_WIDTH * scaleX;        
        const xPosAfterYResizeCompensation = (BASE_STAGE_WIDTH - yScaledAnchorLayerWidth) / 2;    
        const xPosAfterXResizeCompensation = (xScaledAnchorLayerWidth - BASE_STAGE_WIDTH) / 2;
        anchorLayer.x(xPosAfterYResizeCompensation + xPosAfterXResizeCompensation);
        
        // update the transformer rotate anchor offset
        var transformer = stage.findOne(anchorLayerSelector).findOne(transformerSelector);		
        transformer.rotateAnchorOffset(stage.height() / 10);
        
        // call refresh methods
        updatePageImageLayer();
        redoViewport();     
        stage.batchDraw();   
    }
	
	function updatePagePreviewImage(){
		const pageLayer = stage.findOne(pageLayerSelector);
		const pagePreviewImage = pageLayer.findOne('#page');	
		
		pagePreviewImage.position(pageImageContainer.position());		
		pagePreviewImage.rotation(pageImageContainer.rotation());
		pagePreviewImage.skew(pageImageContainer.skew());
		pagePreviewImage.scale(pageImageContainer.scale());
		
		pageLayer.draw();
	}
	
	// updates the page image layer at the back to match the size, scale, and position of the anchor layer
	// where the real data is held
	function updatePageImageLayer(){
		const pageImageLayer = stage.findOne(pageLayerSelector);
		const anchorLayer = stage.findOne(anchorLayerSelector);
		
		pageImageLayer.size(anchorLayer.size());
		pageImageLayer.scale(anchorLayer.scale());
		pageImageLayer.position(anchorLayer.position());
	}
	
	function redoViewport(){
		var viewPortOverlay = constructViewPortOverlay();	
		
		var vpLayer = stage.findOne(viewPortLayerSelector);
		
		vpLayer.destroyChildren();
		vpLayer.add(viewPortOverlay.overlayArea);
		vpLayer.add(viewPortOverlay.cropRect);
	}
	
	function constructViewPortOverlay(){
		var vpLayer = stage.findOne(viewPortLayerSelector);
		
		const vpColor = '#122D42';
		
		const vpHeight = (70/100) * stage.height();
		const vpWidth = vpHeight / ASPECT_RATIO;			
		
		const vpBorderWidth = (stage.width() - vpWidth) / 2;
		const vpBorderHeight = (stage.height() - vpHeight) / 2;
		
		// amount of extra space allowed on the outside to cover any imperfections in the overlay
		const padding = 5;		
		
		//the offset resulting from zooming in/out
		var stageOffset = {
				x: (stage.x() / stage.scaleX()),
				y: (stage.y() / stage.scaleY()),
		} 
		
		var outNW = { x: 0 - stageOffset.x - padding, y: 0 - stageOffset.y - padding};
		var outNE = { x: stage.width() + stageOffset.x + padding, y: 0 - stageOffset.y - padding};
		var outSW = { x: 0 - stageOffset.x - padding, y: stage.height() + stageOffset.y + padding};
		var outSE = { x: stage.width() + stageOffset.x + padding, y: stage.height() + stageOffset.y + padding};	
		
		var inNW = { x: vpBorderWidth, y: vpBorderHeight};
		var inSW = { x: vpBorderWidth, y: vpBorderHeight + vpHeight};
		var inSE = { x: vpBorderWidth + vpWidth, y: vpBorderHeight + vpHeight};
		var inNE = { x: vpBorderWidth + vpWidth, y: vpBorderHeight};
		
		var overlay = new Konva.Line({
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
//			stroke: 'red', //debug only
//			draggable: true, // debug only
			opacity: 0.8,
		});
		
		var dottedCropRect = new Konva.Rect({
			x: inNW.x,
			y: inNW.y,
			width: inNE.x - inNW.x,
			height: inSW.y - inNE.y,
			//fill: 'green',
			stroke: 'black',
			strokeWidth: 1,
			dash: [6, 4],
		});
		
		var result = {
			overlayArea: overlay,
			cropRect: dottedCropRect,
		};
		
		return result;
	}
	
	// mode is boolean; true = zoom in, false = zoom out
	function zoom(mode){	
		var scaleBy = 1.15;		
		var zoomSteps = 2;
		
		// check for +/- zoomSteps
		var zoomLimitReached = false;	
		if(mode === true)
			zoomLimitReached = ((stage.scaleX() * scaleBy) > Math.pow(scaleBy, zoomSteps));
		else
			zoomLimitReached = ((stage.scaleX() / scaleBy) < Math.pow(scaleBy, -zoomSteps));	
		
		if(!zoomLimitReached){
	        var oldScale = stage.scaleX();		
			var newScale = (mode === true) ? oldScale * scaleBy : oldScale / scaleBy;
			
	        var center = {
	        	x: stage.width() / 2,
    			y: stage.height() / 2
	        };

	        var centerTo = {
	        	x: (center.x - stage.x()) / oldScale,
	        	y: (center.y - stage.y()) / oldScale,
	        };

	        stage.scale({ x: newScale, y: newScale });
	
	        var newPos = {
	          x: center.x - centerTo.x * newScale,
	          y: center.y - centerTo.y * newScale,
	        };
	        			
	        stage.position(newPos);
	        
	        redoViewport();
	        stage.batchDraw();			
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
	
    // load page data
	function loadCurrentPage(){
		var currentPageRaw = WORKSPACE_DATA[currentPageNumber];
		
		var result = {
	          x: currentPageRaw.x,
	          y: currentPageRaw.y,
	          image: currentPageRaw.image,
	          width: currentPageRaw.width,
	          height: currentPageRaw.height,
	          rotation: currentPageRaw.rotation,
		};
		
		return result;		
	}
	
	// add current page image to layer
	function reloadCurrentPageImage(){		
		// update the current (invisible) page preview
		pageImageContainer.x(currentPage.x);
		pageImageContainer.y(currentPage.y);
		pageImageContainer.image(currentPage.image);
		pageImageContainer.width(currentPage.width);
		pageImageContainer.height(currentPage.height);
		pageImageContainer.rotation(currentPage.rotation);
		
		// update the actual (visible) preview
		const pageLayer = stage.findOne(pageLayerSelector);
		pageLayer.destroyChildren();
		pageLayer.add(pageImageContainer.clone({ opacity: 1 }));
		
		// update the transformer
		var transformer = stage.findOne(anchorLayerSelector).findOne(transformerSelector);		
		transformer.nodes([pageImageContainer]);
		
		stage.batchDraw();
	}
});