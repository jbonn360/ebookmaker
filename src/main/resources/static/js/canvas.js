$(function() {
	const DEVICE = "kindle";
	const canvas = document.getElementById('canvas');
	const ctx = canvas.getContext('2d');
	// holds data about all transformations done to each page
	const workspaceData = [];

	fitToContainer();
	
	const BASE_CANVAS_WIDTH = canvas.width;
	const BASE_CANVAS_HEIGHT = canvas.height;	
	
	 $("#canvasBaseWidth").html("canvas base width: " + BASE_CANVAS_WIDTH);
	 $("#canvasBaseHeight").html("canvas base height: " + BASE_CANVAS_HEIGHT);
	 $("#canvasWidth").html("canvas width: " + canvas.width);
	 $("#canvasHeight").html("canvas height: " + canvas.height);

	// canvas properties
	var BB = canvas.getBoundingClientRect();
	var offsetX = BB.left;
	var offsetY = BB.top;

	// drag related variables
	var dragok = false;

	// page spawn properties
	//var startX = (BASE_CANVAS_WIDTH - (BASE_CANVAS_HEIGHT / 1.35074626866)) / 2;
	var startX = BASE_CANVAS_WIDTH / 3;
	//var startY =  (5/100) * BASE_CANVAS_HEIGHT;
	var startY =  BASE_CANVAS_HEIGHT / 3;
	var startHeight = (90/100) * BASE_CANVAS_HEIGHT;

	// percentage of the height of the viewport relative to the canvas height
	var viewPortBaseHeightPercent = getViewPortHeightPercent();
	
	// workspace context multipliers
	// zoom related variables
	var zoomMultiplier = 1;
	var canvasResizeMultiplier = {
			x : 1,
			y : 1
	};
	
	var zoomRepositionMultiplier = 1;
	var canvasResizeRepositionMultiplier = 1;

	// initialising components
	resizeViewPort();
	initScrollBar();
	initWorkspaceData();
	initZoomControls();

	// has another page been selected?
	var pageChanged = false;

	// the currently selected page
	var currentPageNumber = 0;

	// container that handles current page graphic image and render processes
	var currentPage = loadCurrentPage();

	// listen for mouse events
	canvas.onmousedown = myDown;
	canvas.ontouchstart = myDown;

	canvas.onmouseup = myUp;
	canvas.onmouseleave = myUp; // stop dragging page if mouse leaves canvas
	canvas.ontouchend = myUp;

	canvas.onmousemove = myMove;
	canvas.ontouchmove = myMove;

	window.onresize = resizeCanvas;

	// call to draw the scene
	draw();

	// clear the canvas
	function clear() {
		// ctx.clearRect(0, 0, WIDTH, HEIGHT);
		ctx.clearRect(0, 0, canvas.width, canvas.height);
	}

	// redraw the scene
	function draw() {
		clear();

		// if the selected page has changed
		if (pageChanged) {
			// currentPage = workspaceData[currentPageNumber];
			currentPage = loadCurrentPage();
			pageChanged = false;
		}

		// redraw page - uses image caching to increase efficiency
		if (!currentPage.image.naturalWidth) {
			currentPage.image.onload = function() {
				ctx.drawImage(currentPage.image, currentPage.x, currentPage.y,
						currentPage.width, currentPage.height);
			};
		} else {
			ctx.drawImage(currentPage.image, currentPage.x, currentPage.y,
					currentPage.width, currentPage.height);
		}
	}

	// handle mousedown events
	function myDown(e) {
		// tell the browser we're handling this mouse event
		e.preventDefault();
		e.stopPropagation();

		// get the current mouse position
		var mx = parseInt(e.clientX - offsetX);
		var my = parseInt(e.clientY - offsetY);

		// test page to see if mouse is inside
		dragok = false;
		// test if the mouse is inside this rect
		if (mx > currentPage.x && mx < currentPage.x + currentPage.width
				&& my > currentPage.y
				&& my < currentPage.y + currentPage.height) {
			// if yes, set that rects isDragging=true
			dragok = true;
			currentPage.isDragging = true;
		}
		// save the current mouse position
		startX = mx;
		startY = my;
	}

	// handle mouseup events
	function myUp(e) {
		// tell the browser we're handling this mouse event
		e.preventDefault();
		e.stopPropagation();

		// clear all the dragging flags
		dragok = false;

		// stop dragging
		currentPage.isDragging = false;
		
		// update the workspace data with the location adjustments. reverse the
		// equation used to apply the zoom so we get the REAL position of the
		// page
		const currentPageOriginal = workspaceData[currentPageNumber];
		const resizeRatioInverse = currentPageOriginal.x / (currentPageOriginal.x * zoomMultiplier);
		const currentPageXNoZoom = repositionAroundAxis(currentPage.x, resizeRatioInverse, canvas.width/2);
		const currentPageYNoZoom = repositionAroundAxis(currentPage.y, resizeRatioInverse, canvas.height/2);
		
//		workspaceData[currentPageNumber].x = currentPageXNoZoom;
//		workspaceData[currentPageNumber].y = currentPageYNoZoom;
	}

	// handle mouse moves
	function myMove(e) {
		// get the current mouse position
		var mx = parseInt(e.clientX - offsetX);
		var my = parseInt(e.clientY - offsetY);
		
		// test - REMOVE ME PL0X
 $("#lblMouseCoords").html(mx + ', ' + my);
 $("#lblMouseCoords2").html("x: " + e.clientX + " - " + offsetX);
 $("#lblMouseCoords3").html("y: " + e.clientY + " - " + offsetY);

		// if mouse is over page change cursor
		if ((mx >= currentPage.x && mx <= (currentPage.x + currentPage.width))
				&& (my >= currentPage.y && my <= (currentPage.y + currentPage.height))) {
			if (canvas.style.cursor !== 'move') {
				canvas.style.cursor = 'move';
			}
		} else {
			if (canvas.style.cursor !== 'default') {
				canvas.style.cursor = 'default';
			}
		}

		// if we're dragging anything...
		if (dragok) {
			// tell the browser we're handling this mouse event
			e.preventDefault();
			e.stopPropagation();

			// calculate the distance the mouse has moved
			// since the last mousemove
			var dx = mx - startX;
			var dy = my - startY;

			// move page by the distance the mouse has moved
			// since the last mousemove
			if (currentPage.isDragging) {
				currentPage.x += dx;
				currentPage.y += dy;
			}

			// redraw the scene with the new rect positions
			draw();

			// reset the starting mouse position for the next mousemove
			startX = mx;
			startY = my;
		}
	}

	function fitToContainer() {
		// Set the internal size to match
		canvas.width = canvas.offsetWidth;
		canvas.height = canvas.offsetHeight;
		
		offsetX = canvas.getBoundingClientRect().left;
		offsetY = canvas.getBoundingClientRect().top;
	}

	function initScrollBar() {
		const selectedPageBGColor = "#F78536"; // save color as SAVE CTA button

		$("#page0").parent().css("background-color", selectedPageBGColor);

		$("#scroll .scrollPageContainer").click(
				function() {
					// switching to the new page
					$("#scroll .scrollPageContainer").css("background-color",
							"transparent");
					$(this).css("background-color", selectedPageBGColor);
					var id = $(this).find('img').attr('id');
					currentPageNumber = id.replace('page', '');
					pageChanged = true;
					draw();
				});
	}

	// populates workspace data with initial values
	function initWorkspaceData() {
		var naturalAspectRatio = -1;

		for (var i = 0; i < pageImageData.length; i++) {
			workspaceData[i] = {
				x : startX,
				y : startY,
				width : -1,
				height : startHeight,
				image : new Image(),
				isDragging : false
			};

			// assign page image source and dimensions using the natural aspect
			// ratio of the image
			workspaceData[i].image.src = pageImageData[i];
			workspaceData[i].image.height = startHeight;
			naturalAspectRatio = workspaceData[i].image.naturalHeight
					/ workspaceData[i].image.naturalWidth;
			workspaceData[i].width = workspaceData[i].image.width = workspaceData[i].height
					/ naturalAspectRatio;
		}
	}
	
	// initialise the 2 zoom buttons at the bottom left
	function initZoomControls() {
		// total zoom levels
		const zoomLevels = 4;
		
		const max = 1;
		const min = 0.5				
		
		const unit = (max - min) / zoomLevels;

		$("#btnZoomIn").click(function() {
			if (zoomMultiplier < max) {
				zoomMultiplier = zoomMultiplier + unit;
				resizeViewPort();
				currentPage = loadCurrentPage();
				draw();
			}
		});

		$("#btnZoomOut").click(function() {
			if (zoomMultiplier > 0.5) {
				zoomMultiplier = zoomMultiplier - unit;
				resizeViewPort();
				currentPage = loadCurrentPage();
				draw();
			}
		});
	}

	function resizeViewPort() {
		// get the aspect ratio
		var aspectRatio = -1;
		if (DEVICE == "kindle") {
			aspectRatio = 1.35074626866;
		} else {
			aspectRatio = 1;
		}

		var overlayGrid = $("#workspace #overlay");

		// get the final height percent and set it
		const heightPercent = viewPortBaseHeightPercent * zoomMultiplier;
		overlayGrid.css("grid-template-rows", "auto " + heightPercent
				+ "% auto");

		// get the height in px and set the width
		const height = $("#workspace #viewPort").height();
		var width = height / aspectRatio;

		overlayGrid.css("grid-template-columns", "auto " + width + "px auto");
	}

	function resizeCanvas() {
		var oldWidth = canvas.width;
		var oldHeight = canvas.height;

		fitToContainer();
		
		 $("#canvasWidth").html("canvas width: " + canvas.width);
		 $("#canvasHeight").html("canvas height: " + canvas.height);
		
		canvasResizeMultiplier.y = canvas.height / BASE_CANVAS_HEIGHT;
		canvasResizeMultiplier.x = canvas.width / BASE_CANVAS_WIDTH;
		
		// console.log(canvasResizeMultiplier + ' = ' + canvas.height + " / " +
		// BASE_CANVAS_HEIGHT)
		
		currentPage = loadCurrentPage();
		
		// repositionPageOnCanvasSizeChange(oldWidth, oldHeight);
		// resizePageOnCanvasSizeChange(oldHeight);
		resizeViewPort();
		
		// test - REMOVE ME PL0X
		 $("#canvasWidth").html("canvas width: " + canvas.width);
		 $("#canvasHeight").html("canvas height: " + canvas.height);

		draw();
	}

	function repositionPageOnCanvasSizeChange(canvasOldWidth, canvasOldHeight) {
		var oldMidX = canvasOldWidth / 2;
		var newMidX = canvas.width / 2;

		var resizeRatioY = canvas.height / canvasOldHeight;

		currentPage.x = newMidX
				- (oldMidX - currentPage.x);
		
		currentPage.x = repositionAroundAxis(currentPage.x, canvasResizeMultiplier.x, canvas.width / 2);

		currentPage.y = currentPage.y * resizeRatioY;
	}

// function resizePageOnCanvasSizeChange(canvasOldHeight) {
// // change page height and width to stay to scale while maintaining the
// // aspect ratio of the page image
// var naturalAspectRatio = currentPage.image.naturalHeight
// / currentPage.image.naturalWidth;
// var oldWidth = currentPage.width;
//
// currentPage.height = currentPage.image.height = currentPage.height
// * (canvas.height / canvasOldHeight);
//
// currentPage.width = currentPage.image.width = currentPage.height
// / naturalAspectRatio;
//
// var resizeRatio = currentPage.width / oldWidth;
// currentPage.x = repositionAroundAxis(currentPage.x, resizeRatio, canvas.width
// / 2);
// }
	
	function repositionAroundAxis(position, resizeRatio, axis){
		// reposition the entered position around axis according resizeRatio
		// I.E, keep it looking like the shrinking and expanding is
		// happening around the axis
		var distanceFromAxis = position - axis;
		var newDistanceFromAxis = distanceFromAxis * resizeRatio;

		return position + (newDistanceFromAxis - distanceFromAxis);
	}
	
	//position = coord of page
	//size = the size of the side of the page along the axis of 'position'
	// isX = if position lies along the vertical or horizontal axis
	function repositionAroundMid(basePosition, size, isX){		
		var canvasMid;
		var baseCanvasMid;
		
		if(isX){			
			canvasMid = canvas.width / 2;
			baseCanvasMid = BASE_CANVAS_WIDTH / 2;
			
			// the real distance from the real mid
			const baseDistanceFromMid = baseCanvasMid - basePosition;
			
			// apply the zoom factor and Y resize factor to the distance from mid 
			// to get the apparent distance
			const distanceFromMid = baseDistanceFromMid * zoomMultiplier * canvasResizeMultiplier.y;
			
			// get the apparent position by going to the 'apparent' canvas mid
			// and moving by the apparent distance
			const position = canvasMid - distanceFromMid;
			
			return position;
		}else{
			canvasMid = canvas.height / 2;
			
			// the apparent position without any zoom
			const positionNoZoom = basePosition * canvasResizeMultiplier.y;
			
			// the actual apparent position with zoom applied 
			const position = repositionAroundAxis(positionNoZoom, zoomMultiplier, canvasMid);
			
			return position;
		}		
	}

	// gets the viewport height as a percentage of the canvas height
	// zoom multiplier IS factored in
	function getViewPortHeightPercent() {
		const viewPort = $("#workspace #viewPort");
		return (viewPort.height() / viewPort.parent().height()) * 100;
	}
	
	// loads current page's graphical representation and applies
	// zoom to it
	function loadCurrentPage(){
		const currentPageRaw = workspaceData[currentPageNumber];		
		const zoomResizeRatio = (currentPageRaw.x * zoomMultiplier) / currentPageRaw.x;
		
		var result = {
				x : repositionAroundMid(currentPageRaw.x, currentPageRaw.width, true),
				y : repositionAroundMid(currentPageRaw.y, currentPageRaw.height, false),
				width : currentPageRaw.width * zoomMultiplier * canvasResizeMultiplier.y,
				height : currentPageRaw.height * zoomMultiplier * canvasResizeMultiplier.y,
				image : currentPageRaw.image,
				isDragging : currentPageRaw.isDragging
		};
		
		// console.log(currentPageRaw.x + " needs to become " + result.x);
		
		// console.log("width: " + currentPageRaw.width + " * " + zoomMultiplier
		// + " * " + canvasResizeMultiplier);
		
		 $("#pageX").html("page x: " + result.x);
		 $("#pageY").html("page y: " + result.y);
		
		return result;
	}
});