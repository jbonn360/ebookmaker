$(function() {
	// // ------------------------------------------------ INIT VARIABLES -----------------------------------------------------------------
	//const DEBUG = true;
	//const DEVICE = "kindle";
	const DEVICE_WIDTH = getUrlVars()["width"];
	const DEVICE_HEIGHT = getUrlVars()["height"];
	const ASPECT_RATIO = getAspectRatio(DEVICE_WIDTH, DEVICE_HEIGHT);
	
	// containers of the stage(canvas)
	const container = $('#konvaContainer');
	const parentContainer = container.parent();
	
	const pageSelector = '#page';
	const dottedCropRectSelector = '#dottedCropRect';
	
	const anchorLayerSelector = '#anchorLayer';
	const viewPortLayerSelector = '#viewPortLayer';
	const pageLayerSelector = '#pageLayer';
	const backGroundLayerSelector = '#bgLayer';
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
	var currentCropNumber = 0;
	
	// konva image object that will hold all the page preview data. it'll be added to the 
	// anchor layer with its opacity set to 0 as we want the anchors to show on top of the
	// viewport layer but we want the page image to appear below the layer. we do this by cloning 
	// the invisible object to a back layer, making it visible, and keeping its transformations in sync.
	var currentPage = initPageObject();
	
	// these must come AFTER page init
	initAnchorLayer();		// top most layer - anchors here
	initPageLayer();		// page layer - page image here
	initViewPortLayer();	// middle layer - view port overlay here	 	
	initTransformer();	
	setLayersZIndex();
	
	// used to store initial viewport location just in case a window resize occurrs
	// and viewport values change. will be sent to the server when the save button is clicked
	// must come after viewport layer initialisation, obviously
	const BASE_VIEW_PORT = getViewPort(); 
	
	initScrollBar();
	initZoomControls();
	initCropControls();
	initTrashButton();
	initResetButton();
	
	initSaveButton();
	
	stage.findOne(pageLayerSelector).draw();
	stage.findOne(anchorLayerSelector).draw();
	
	// ------------------------------------------------- EVENT BINDING -----------------------------------------------------------
	
	// windows resize
	window.onresize = resizeStage;
	
	// TEST - REMOVE ME
	stage.on('click', function(e) {				
		//console.log(BASE_VIEW_PORT);		
		//console.log(WORKSPACE_DATA[currentPageNumber]);
		//console.log('---------------------------------------------');
		//getRelativeMatrix();
		//console.log(currentPage.getTransform().m);
		//console.log(stage.findOne(viewPortLayerSelector).findOne(dottedCropRectSelector));
		//REMOVE ME PL0X		
		//console.log(currentPage);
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
		var layer = new Konva.Layer({
			id: anchorLayerSelector.slice(1),
		});					
		layer.add(currentPage);
		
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
		
		// init the background layer - white crop area rect goes here
		initBackgroundLayer(viewPortOverlay.bgWhiteRect);
	}
	
	function initPageLayer(){
		// 'hitGraphEnabled: false' disables all events on this layer
		var pageLayer = stage.findOne(anchorLayerSelector).clone({ hitGraphEnabled: false });
		pageLayer.id(pageLayerSelector.slice(1));
		
		const pageClone = pageLayer.getChildren()[0];
		
		pageClone.opacity(1);		
		
		stage.add(pageLayer);	
		
		// keep the page image preview at the back in sync with 
		// the actual, invisible placeholder on the front
		currentPage.on('dragmove rotationChange scaleXChange scaleYChange', syncPagePreview);
	}
	
	function initBackgroundLayer(bgRect){		
		var layer = new Konva.Layer({
			id: backGroundLayerSelector.slice(1),
		});				

		layer.add(bgRect);
		
		stage.add(layer);
	}
	
	function initPageObject(){
		var pageObject = new Konva.Image({
			id: pageSelector.slice(1),
			draggable: true,
			opacity: 0, // set opacity to 0 as we don't want this (front) page showing
		});	
		
		pageObject.on('mouseenter', function(){
			stage.container().style.cursor = 'move';
		});
		
		pageObject.on('mouseleave', function(){
			stage.container().style.cursor = 'default';
		});
		
		pageObject.on('mouseup touchend', function(){
			WORKSPACE_DATA[currentPageNumber].crops[currentCropNumber].x = pageObject.x();
			WORKSPACE_DATA[currentPageNumber].crops[currentCropNumber].y = pageObject.y();
		});
		
		pageObject.on('rotationChange', function(){
			WORKSPACE_DATA[currentPageNumber].crops[currentCropNumber].x = pageObject.x();
			WORKSPACE_DATA[currentPageNumber].crops[currentCropNumber].y = pageObject.y();
			WORKSPACE_DATA[currentPageNumber].crops[currentCropNumber].rotation = pageObject.rotation();
			
/*			console.log('x: ' + pageObject.x());
			console.log('y: ' + pageObject.y());
			console.log('rotation: ' + pageObject.rotation());
			console.log('---------------------------');*/
		});
		
		pageObject.on('scaleXChange', function(){
			WORKSPACE_DATA[currentPageNumber].crops[currentCropNumber].x = pageObject.x();
			WORKSPACE_DATA[currentPageNumber].crops[currentCropNumber].y = pageObject.y();
			WORKSPACE_DATA[currentPageNumber].crops[currentCropNumber].scaleX = pageObject.scaleX();
		});
		
		pageObject.on('scaleYChange', function(){
			WORKSPACE_DATA[currentPageNumber].crops[currentCropNumber].x = pageObject.x();
			WORKSPACE_DATA[currentPageNumber].crops[currentCropNumber].y = pageObject.y();
			WORKSPACE_DATA[currentPageNumber].crops[currentCropNumber].scaleY = pageObject.scaleY();
		});
		
		pageObject = loadCurrentPageObject(pageObject);

		return pageObject;
	}
	
	// set the depth order of the layers
	function setLayersZIndex(){
		stage.findOne(backGroundLayerSelector).zIndex(0);
		stage.findOne(pageLayerSelector).zIndex(1);
		stage.findOne(viewPortLayerSelector).zIndex(2);
		stage.findOne(anchorLayerSelector).zIndex(3);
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
			nodes: [currentPage],
			rotateAnchorOffset: (stage.height() / 10),
			
		});
		
		stage.findOne(anchorLayerSelector).add(transformer);	
	}
	
	// --------------------------------------------------- JS INIT --------------------------------------------------------------
	
	function initScrollBar() {
		const selectedPageBGColor = "#F78536"; // save color as SAVE CTA button

		$("#page0").parent().css("background-color", selectedPageBGColor);

		$("#scroll .scrollPageContainer").click(function() {
			//highlighting the newly selected page in the scroll bar
			$("#scroll .scrollPageContainer").css("background-color", "transparent");
			$(this).css("background-color", selectedPageBGColor);
			
			// switching to the new page
			var id = $(this).find('img').attr('id');			
			currentPageNumber = id.replace('page', '');		
			goToCrop(0);
			updateCropControls();
			refreshCurrentPage();
		});
	}
	
	// populates workspace data with initial values
	function initWorkspaceData() {
		var naturalAspectRatio = -1;
		var result = [];

		for (var i = 0; i < pageImageData.length; i++) {
			result[i] = {
				image : new Image(),
				width : -1,
				height : startHeight,
				crops: [{
					x : startX,
					y : startY,
					rotation : 0,
					scaleX: 1,
					scaleY: 1,
				}],
			};

			// set page image source & height
			result[i].image.src = pageImageData[i];
			result[i].image.height = startHeight;
			
			// natural aspect ratio of the image
			naturalAspectRatio = result[i].image.naturalHeight
					/ result[i].image.naturalWidth;
			
			//set width of the object and image according to startHeight and natural
			// aspect ratio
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
	
	function initCropControls() {
		$("#prevCrop").click(function() {		
			if(currentCropNumber > 0){
				goToCrop(currentCropNumber - 1);
				refreshCurrentPage();
				
				$("#nextCrop").show();				
				$("#addCrop").hide();
				
				if(currentCropNumber == 0){
					$("#prevCrop").hide();
				}	
			}		
		});
		
		$("#nextCrop").click(function() {
			var currentTotalCrops = WORKSPACE_DATA[currentPageNumber].crops.length;
			if(currentCropNumber + 1 < currentTotalCrops){
				goToCrop(currentCropNumber + 1);
				refreshCurrentPage();
				
				$("#prevCrop").show();
				
				if(currentCropNumber + 1 == currentTotalCrops){
					$("#nextCrop").hide();
					$("#addCrop").show();
				}			
			}
		});

		$("#addCrop").click(function() {
			WORKSPACE_DATA[currentPageNumber].crops.push({
				x : startX,
				y : startY,
				rotation : 0,
				scaleX: 1,
				scaleY: 1,
			});	
			goToCrop(currentCropNumber + 1);
			refreshCurrentPage();
			$("#prevCrop").show();
		});
	}
	
	function initTrashButton(){
		$("#btnTrash").click(function() {
			var totalCrops = WORKSPACE_DATA[currentPageNumber].crops.length;
			
			// if there's more than 1 crop
			if(totalCrops > 1){
				// remove the current cropped page
				WORKSPACE_DATA[currentPageNumber].crops.splice(currentCropNumber, 1);
				
				// refresh total crops
				totalCrops = WORKSPACE_DATA[currentPageNumber].crops.length;
				
				// if we're not on the last crop, stay on the current crop index 
				// (which is the next crop as the current one was just deleted)
				if(currentCropNumber + 1 <= totalCrops)
					goToCrop(currentCropNumber);
				else
					goToCrop(currentCropNumber - 1);	// if we're on the last crop, just go to the previous index						
				
				// update the UI controls
				if(currentCropNumber > 0){
					$("#prevCrop").show();

					if(currentCropNumber + 1 >= totalCrops){
						$("#nextCrop").hide();
						$("#addCrop").show();						
					}
				}else{
					$("#prevCrop").hide();	
					
					if(totalCrops <= 1){
						$("#nextCrop").hide();
						$("#addCrop").show();
					}					
				}
				
				// refresh the book page on the workbench
				refreshCurrentPage();
			}
		});	
	}
	
	function initResetButton(){
		$("#btnReset").click(function() {
			WORKSPACE_DATA[currentPageNumber].crops[currentCropNumber] = {
				x : startX,
				y : startY,
				rotation : 0,
				scaleX: 1,
				scaleY: 1,
			};	
			refreshCurrentPage();
		});
	}
	
	//initTestButton();
	function initTestButton(){
		$("#btnTest").click(function(event) {
			event.preventDefault();
			$.ajax({				
				type : "GET",
				url : "/downloadTest",
				//contentType : "application/json",
				//data: JSON.stringify(workbenchData),
				/*success: function(result, textStatus, request){
					download(result, "testest.pdf", "application/pdf");
				}*/
			});
		});
	}
	
// check this out: https://stackoverflow.com/questions/993834/adding-post-parameters-before-submit/993897	
	function initSaveButton(){
		$("#btnSave").click(function(event) {
			event.preventDefault();
			
			var customMatrix = getRelativeMatrix();
			
			
			var workbenchData = {
				viewPort : BASE_VIEW_PORT,			
				pages: WORKSPACE_DATA,
				matrix: getRelativeMatrix(),
				screenSize: {
					width: DEVICE_WIDTH,
					height: DEVICE_HEIGHT,
				}
			}
			
			$.ajax({				
				type : "POST",
				url : "/download",
				contentType : "application/json",
				data: JSON.stringify(workbenchData),
				success: function(result, textStatus, request){
					//console.log(result);
					
					//black boxes
					//var blob=new Blob([result]);
				    //var link=document.createElement('a');
				    //link.href=window.URL.createObjectURL(blob);
				    //link.download="aqaq.pdf";
				    //link.click();
					
					// black boxes
					download(result, "bad.pdf", "application/pdf");
					
					//var type = request.getResponseHeader('Content-Type');
					//console.log(type);
					
					//var blob = new Blob([result], { type: type });
					//var downloadUrl = URL.createObjectURL(blob);
					//console.log(downloadUrl);
					
					// use HTML5 a[download] attribute to specify filename
	                //var a = document.createElement("a");
	                // safari doesn't support this yet
	                //if (typeof a.download === 'undefined') {
	                //    window.location = downloadUrl;
	               // } else {
	                //    a.href = downloadUrl;
	               //     a.download = filename;
	                //    document.body.appendChild(a);
	                //    a.click();
	                //}
				}
				//success: download.bind(result, "blee.pdf", "application/pdf")
			});
		});
	}
	
	// gets the transform matrix for the current page relative to the viewport
	function getRelativeMatrix() {	
		var currentMatrix = currentPage.getTransform().m;
		
		var cropRect = stage.findOne(viewPortLayerSelector).findOne(dottedCropRectSelector);
		
		var result = [];
		result[0] = currentMatrix[0];
		result[1] = currentMatrix[1];
		result[2] = currentMatrix[2];
		result[3] = currentMatrix[3];
		result[4] = currentMatrix[4] - cropRect.x();
		result[5] = currentMatrix[5] - cropRect.y();
		
		return result;
	}

	// ----------------------------------------- RESIZE FUNCTIONS ------------------------------------------------------------------
	
    function resizeStage() {     	
    	// these 2 lines refresh the parent container size thoroughly as a bug is present wherein
    	// the parent container size (especially height) evaluates to a number 
    	// slightly less than the actual amount when the browser page is resized to a certain amount. 
    	// when stage.width(x)/.height(x) is called beforehand it seems to evaluate correctly.
        stage.width(1);
        stage.height(1);
        
        // fit stage into parent of the konva container div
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
        resizePageImageLayer();
        
        redoViewport();     
        stage.batchDraw();   
    }
	
	// updates the page image layer at the back to match the size, scale, and position of the anchor layer
	// where the real data is held
	function resizePageImageLayer(){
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
				
		var bgLayer = stage.findOne(backGroundLayerSelector);
		
		bgLayer.destroyChildren();
		bgLayer.add(viewPortOverlay.bgWhiteRect);
	}
	
	function constructViewPortOverlay(){
		const vpColor = '#122D42';
		const vpOpacity = 0.8;
		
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
			opacity: vpOpacity,
		});
		
		var dottedCropRect = new Konva.Rect({
			id: dottedCropRectSelector.slice(1),
			x: inNW.x + 0.5,
			y: inNW.y + 0.5,
			width: inNE.x - inNW.x - 1,
			height: inSW.y - inNE.y - 1,
			stroke: 'black',
			strokeWidth: 1,
			dash: [6, 4],
		});
		
		var bgWhiteRect = dottedCropRect.clone({
			fill: 'white',
			opacity: 0.25,
			strokeWidth: 0,
		})
		
		var result = {
			overlayArea: overlay,
			cropRect: dottedCropRect,
			bgWhiteRect: bgWhiteRect,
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
	function getAspectRatio(width, height){
		//var aspectRatio = 1;
		
		//if (device == "kindle") {
		//	aspectRatio = 1.35074626866;
		//}
		
		var aspectRatio = height / width;
		
		return aspectRatio;
	}
	
	function syncPagePreview(){
		const pageLayer = stage.findOne(pageLayerSelector);
		const visiblePagePreview = pageLayer.findOne(pageSelector);	
		
		visiblePagePreview.position(currentPage.position());		
		visiblePagePreview.rotation(currentPage.rotation());
		visiblePagePreview.skew(currentPage.skew());
		visiblePagePreview.scale(currentPage.scale());
		
		pageLayer.draw();
		
//		var testRect = new Konva.Rect({
//			fill: 'yellow',
//			x: currentPage.x(),
//			y: currentPage.y(),
//			width: 5,
//			height: 5,
//		});
//		
//		stage.findOne(anchorLayerSelector).add(testRect);
//		stage.findOne(anchorLayerSelector).draw();
	}
	
	// add current page image to layer
	function refreshCurrentPage(){		
		// update the current (invisible) page preview
		currentPage = loadCurrentPageObject(currentPage);
		
		// update the actual visible preview by re-cloning the invisible one
		// and making it visible
		const pageLayer = stage.findOne(pageLayerSelector);
		pageLayer.destroyChildren();
		pageLayer.add(currentPage.clone({ opacity: 1 }));
		
		// reattach the transformer
		var transformer = stage.findOne(anchorLayerSelector).findOne(transformerSelector);		
		transformer.nodes([currentPage]);
		
		stage.batchDraw();
	}
	
    // we need the old page object to preserve unchanging konva properties
	// that will remain constant regardless of which page we're on
	function loadCurrentPageObject(oldPage){
		const pageData = WORKSPACE_DATA[currentPageNumber];		
		
		var result = oldPage;		
		
		result.image(pageData.image);
		
		result.x(pageData.crops[currentCropNumber].x);
		result.y(pageData.crops[currentCropNumber].y);		
		
		result.rotation(pageData.crops[currentCropNumber].rotation);
		
		result.scaleX(pageData.crops[currentCropNumber].scaleX);
		result.scaleY(pageData.crops[currentCropNumber].scaleY);	
		
		return result;		
	}
	
	function updateCropControls(){
		var currentCropsAmount = WORKSPACE_DATA[currentPageNumber].crops.length;
		
		$("#prevCrop").hide();
		
		if(currentCropsAmount == 1){
			$("#nextCrop").hide();				
			$("#addCrop").show();			
		}else{
			$("#nextCrop").show();				
			$("#addCrop").hide();
		}
	}
	
	function goToCrop(cropNumber){
		currentCropNumber = cropNumber;
		
		var currentCropsAmount = WORKSPACE_DATA[currentPageNumber].crops.length;
		var cropsIndicatorText = (currentCropNumber + 1) + '/' + currentCropsAmount	
		
		$('#currCrop').text(cropsIndicatorText);		
	}
	
	function getViewPort(){
		var dottedCropRect = stage.findOne(viewPortLayerSelector).findOne(dottedCropRectSelector);

		return {
			x: dottedCropRect.x(),
			y: dottedCropRect.y(),
			width: dottedCropRect.width(),
			height: dottedCropRect.height(),		
		};	
	}
	
	// ----------------------------------------- UTILS ------------------------------------------------------------------
	
	function getUrlVars()
	{
	    var vars = [], hash;
	    var hashes = window.location.href.slice(window.location.href.indexOf('?') + 1).split('&');
	    for(var i = 0; i < hashes.length; i++)
	    {
	        hash = hashes[i].split('=');
	        vars.push(hash[0]);
	        vars[hash[0]] = hash[1];
	    }
	    return vars;
	}
});