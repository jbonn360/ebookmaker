$(function() {
	const DEBUG = false;
	const DEVICE = "kindle";
	const ASPECT_RATIO = getAspectRatio(DEVICE);
	
	// rotate and resize grab points
	const ANCHOR_POINT_SIZE = 10;
	const ROTATE_ANCHOR_DISTANCE = 50;
	const RESIZE_ICON = new Image();
	RESIZE_ICON.src = './img/Ellipse 8@2x.png';
	const ROTATE_ICON = new Image();
	ROTATE_ICON.src = './img/Rectangle 19@2x.png';
	const RESIZE_ICON_2 = new Image();
	RESIZE_ICON_2.src = './img/Rectangle 18@2x.png';
	
	const canvas = document.getElementById('canvas');
	const ctx = canvas.getContext('2d');
	
	// holds data about all transformations done to each page
	const workspaceData = [];

	// MUST be called before anything involving canvas width/height
	fitCanvasToContainer();
	
	// MUST come after fitting the canvas
	const BASE_CANVAS_WIDTH = canvas.width;
	const BASE_CANVAS_HEIGHT = canvas.height;	

	// canvas properties
	var BB = canvas.getBoundingClientRect();
	var offsetX = BB.left;
	var offsetY = BB.top;

	// drag related variables
	var dragok = false;
	var mouseDragStart = {
			x : 0,
			y : 0
	}
	
	// rotation related variables
	var rotating = false;

	// page spawn properties	
	var startHeight = (90/100) * BASE_CANVAS_HEIGHT;	
	var startX = (BASE_CANVAS_WIDTH / 2) - ((startHeight / ASPECT_RATIO) /2);
	var startY = (BASE_CANVAS_HEIGHT / 2) - (startHeight / 2);

	// percentage of the height of the viewport relative to the canvas height
	var viewPortBaseHeightPercent = getViewPortHeightPercent();
	
	// workspace context multipliers
	var zoomMultiplier = 0.75;
	var canvasResizeMultiplier = {
			x : 1,
			y : 1
	};

	// initialising components
	resizeViewPort();
	initScrollBar();
	initWorkspaceData();
	initZoomControls();

	// the currently selected page
	var currentPageNumber = 0;
	// container that handles current page graphic image and render processes
	var currentPage = loadCurrentPage();

	// ------------------------------------------------- EVENT BINDING -----------------------------------------------
	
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
	
	// --------------------------------------------------- RENDERING -------------------------------------------------

	// clear the canvas
	function clear() {
		ctx.clearRect(0, 0, canvas.width, canvas.height);
	}

	// redraw the scene
	function draw() {
		clear();
		
		if(DEBUG)
			refreshDebugInfo();

		drawPage();	
	}
	
	function drawPage(){		
		// draw the current page image - uses image caching to increase efficiency		
		cacheDrawImage(currentPage.image, currentPage.x, currentPage.y,
				currentPage.width, currentPage.height, currentPage.rotation);
		
		// draw the resize and rotate anchor grab points
		// can't use the cacheDrawImage function as it doesn't work with redrawing the 
		// same image multiple times
		cacheDrawResizePoints();
		
		cacheDrawRotateAnchor();
	}
	
	function cacheDrawRotateAnchor(){
		// increase size because rotated squares appear smaller
		const iconSize = ANCHOR_POINT_SIZE + (ANCHOR_POINT_SIZE / 3);	
		
		const anchorX = currentPage.x + currentPage.width + ROTATE_ANCHOR_DISTANCE;
		const anchorY = currentPage.y + (currentPage.height / 2) - (iconSize / 2);	
		
		const pageWidthHalf = currentPage.width / 2;
		const pageHeightHalf = currentPage.height / 2;
		const pageCenter = {x: currentPage.x + pageWidthHalf, y: currentPage.y + pageHeightHalf};
		
		const invertedRotation = 360 - currentPage.rotation;
		
		const rotatedPosition = applyRotation({x: anchorX, y: anchorY}, pageCenter, invertedRotation);
		
		cacheDrawImage(ROTATE_ICON, rotatedPosition.x, rotatedPosition.y, iconSize, iconSize, currentPage.rotation);
	}
	
	function cacheDrawResizePoints(){
		// draw the current page image - uses image caching to increase efficiency
		if (!RESIZE_ICON.naturalWidth && !RESIZE_ICON_2.naturalWidth) {
			RESIZE_ICON.onload = RESIZE_ICON_2.onload = function() {
				drawResizePoints();
			};
		} else {
			drawResizePoints();
		}
	}
	
	// anchor grab points icons for resize
	function drawResizePoints(){
		const iconSize = ANCHOR_POINT_SIZE;
		
		const iconSizeHalf = ANCHOR_POINT_SIZE / 2;
		const pageWidthHalf = currentPage.width / 2;
		const pageHeightHalf = currentPage.height / 2;
		const pageCenter = {x: pageWidthHalf, y: pageHeightHalf};
		
		var rotatedPosition;
		
		// _______________________________________ TOP _________________________________________
		//top left
		drawImage(RESIZE_ICON, currentPage.x - iconSizeHalf, currentPage.y - iconSizeHalf, iconSize, iconSize, 0);		
		// top right
		drawImage(RESIZE_ICON, currentPage.x + currentPage.width - iconSizeHalf, currentPage.y - iconSizeHalf, iconSize, iconSize, 0);
		// top center
		drawImage(RESIZE_ICON_2, currentPage.x + pageWidthHalf - iconSizeHalf, currentPage.y - iconSizeHalf, iconSize, iconSize, 0);
		
		// _______________________________________ CENTER _________________________________________
		// left center
		drawImage(RESIZE_ICON_2, currentPage.x - iconSizeHalf, currentPage.y + pageHeightHalf - iconSizeHalf, iconSize, iconSize, 0);
		// right center
		drawImage(RESIZE_ICON_2, currentPage.x + pageWidthHalf - iconSizeHalf, currentPage.y + currentPage.height-iconSizeHalf, iconSize, iconSize, 0);
		
		
		// _______________________________________ BOTTOM _________________________________________
		// bottom left
		drawImage(RESIZE_ICON, currentPage.x - iconSizeHalf, currentPage.y + currentPage.height-iconSizeHalf, iconSize, iconSize, 0);
		// bottom right
		drawImage(RESIZE_ICON, currentPage.x + currentPage.width - iconSizeHalf, currentPage.y + currentPage.height - iconSizeHalf, iconSize, iconSize, 0);	
		// bottom center
		drawImage(RESIZE_ICON_2, currentPage.x + currentPage.width - iconSizeHalf, currentPage.y + pageHeightHalf - iconSizeHalf, iconSize, iconSize, 0);
	}
	
	
	function cacheDrawImage(img, x, y, width, height, rotation){
		// draw the current page image - uses image caching to increase efficiency
		if (!img.naturalWidth) {
			img.onload = function() {
				drawImage(img, x, y, width, height, rotation);
			};
		} else {
			drawImage(img, x, y, width, height, rotation);
		}
	}
	
	// draw the actual selected page image
	function drawImage(img, x, y, width, height, deg, rotationCenter){
	    // Store the current context state (i.e. rotation, translation etc..)
	    ctx.save()

	    //Convert degrees to radian 
	    var rad = deg * Math.PI / 180;

	    //Set the origin to the center of the image
		ctx.translate(x + width / 2, y + height / 2);	    

	    //Rotate the canvas around the origin
	    ctx.rotate(rad);

	    //draw the image    
	    ctx.drawImage(img,width / 2 * (-1), height / 2 * (-1), width, height);

	    // Restore canvas state as saved from above
	    ctx.restore();
	}
	
	// ------------------------------------------------ MOUSE-RELATED SHIZZ ----------------------------------------------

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
		if (mouseIsOnPage(mx, my)) {
			// if yes, set that rects isDragging=true
			dragok = true;
			currentPage.isDragging = true;
		} 
		else if (mouseIsOnRotateAnchor(mx, my)){
			dragok = true;
			rotating = true;
		}
		
		// save the current mouse position
		mouseDragStart.x = mx;
		mouseDragStart.y = my;
	}

	// handle mouse moves
	function myMove(e) {
		// get the current mouse position
		var mx = parseInt(e.clientX - offsetX);
		var my = parseInt(e.clientY - offsetY);
		
		if(DEBUG)
			refreshMousePosition(mx, my, e.clientX, e.clientY, offsetX, offsetY);
		
//		const mousePosition = {x : mx, y : my}
//		const pageCenter = 
//			{x : currentPage.x + (currentPage.width / 2), 
//				y : currentPage.y + (currentPage.height / 2)}
//		getAngleToCenter(mousePosition, pageCenter);
		
		// change the cursor image if necessary
		handleMouseCursor(mx, my);

		// if we're dragging anything...
		if (dragok) {
			// tell the browser we're handling this mouse event
			e.preventDefault();
			e.stopPropagation();

			// move page by the distance the mouse has moved
			// since the last mousemove
			if (currentPage.isDragging) {
				// calculate the distance the mouse has moved
				// since the last mousemove
				const dx = mx - mouseDragStart.x;
				const dy = my - mouseDragStart.y;
				
				// add distance to current locations
				currentPage.x += dx;
				currentPage.y += dy;
			} else if (rotating){
				// page center will be the axis of rotation
				const pageCenter = 
					{x : currentPage.x + (currentPage.width / 2), 
						y : currentPage.y + (currentPage.height / 2)};
				
				// current mouse position
				const mousePosition = {x : mx, y : my}
						
				// the starting and the current angle of the mouse to the page center
				const startAngle = getAngleToCenter(mouseDragStart, pageCenter);
				const currentAngle = getAngleToCenter(mousePosition, pageCenter);
				
				// the difference in the angles
				const angleChange = currentAngle - startAngle;
				
				// add the angle change to the current angle 
				// (uses same premise as drag above)
				currentPage.rotation += angleChange;
			}

			// redraw the scene with the new rect positions
			draw();

			// reset the starting mouse position for the next mousemove
			mouseDragStart.x = mx;
			mouseDragStart.y = my;
		} 		
	}
	
	// handle mouseup events
	function myUp(e) {
		// tell the browser we're handling this mouse event
		e.preventDefault();
		e.stopPropagation();
		
		// clear all the dragging flags
		dragok = false;

		if(currentPage.isDragging){
			// stop dragging
			currentPage.isDragging = false;
			
			// update the workspace data with the location adjustments. reverse the
			// equation used to get the apparent position so we get the REAL position of the
			// page
			const currentPageBaseX = getBasePosition(currentPage.x, true);
			const currentPageBaseY = getBasePosition(currentPage.y, false);
			
			workspaceData[currentPageNumber].x = currentPageBaseX;
			workspaceData[currentPageNumber].y = currentPageBaseY;
		} else if (rotating){
			rotating = false;
			
			workspaceData[currentPageNumber].rotation = currentPage.rotation;
		}
	}
	
	function handleMouseCursor(mouseX, mouseY){
		const onPageEdge = mouseIsOnPageEdge(mouseX, mouseY);
				
		if (mouseIsOnPage(mouseX, mouseY)) {
			// if mouse is over page change cursor
			if (canvas.style.cursor !== 'move')
				canvas.style.cursor = 'move';		
		}				
		else if(mouseIsOnRotateAnchor(mouseX, mouseY)){
			if(dragok){
				// if mouse is over page rotate anchor change cursor
				if (canvas.style.cursor !== 'grabbing')
					canvas.style.cursor = 'grabbing';	
			}else{
				// if mouse is over page rotate anchor change cursor
				if (canvas.style.cursor !== 'grab')
					canvas.style.cursor = 'grab';	
			}
			
		}
		else if(onPageEdge){	
			// if mouse is over page edge
			if(onPageEdge == 'top' || onPageEdge == 'bottom'){
				if (canvas.style.cursor !== 'n-resize')
					canvas.style.cursor = 'n-resize';	
			} else {
				if (canvas.style.cursor !== 'w-resize')
					canvas.style.cursor = 'w-resize';
			}				
		}
		else {
			if (canvas.style.cursor !== 'default')
				canvas.style.cursor = 'default';			
		}
	}
	
	function applyRotation(position, center, degrees){
		const radians = degrees * Math.PI / 180;
	    
		const cos = Math.cos(radians);
		const sin = Math.sin(radians);
		
		const result = {};
        
        result.x = (cos * (position.x - center.x)) + (sin * (position.y - center.y)) + center.x,
        result.y = (cos * (position.y - center.y)) - (sin * (position.x - center.x)) + center.y;
		
		return result;
	}
	
	function getAngleToCenter(position, center){
		const distanceX = position.x - center.x;
		const distanceY = position.y - center.y;
		
		const angleRadians = Math.atan2(distanceX, -distanceY); // calculate tangent, range [-PI, PI]
		
		var angle = angleRadians * 180 / Math.PI; // rads to degs, range [-180, 180]
		
		if (angle < 0) 
			angle = 360 + angle; // range [0, 360]
		
		return angle;
	}
	
	function mouseIsOnPage(mouseX, mouseY){
		var result = false;

		const pageCenter = { x : currentPage.x + (currentPage.width / 2), y : currentPage.y + (currentPage.height / 2)};
		const mouse = applyRotation({ x : mouseX, y : mouseY}, pageCenter, currentPage.rotation);
		
		//ctx.fillRect(mouse.x, mouse.y, 10, 10);
		
		if ((mouse.x >= currentPage.x && mouse.x <= (currentPage.x + currentPage.width))
				&& (mouse.y >= currentPage.y && mouse.y <= (currentPage.y + currentPage.height))) {
			result = true;
		}
		
		return result;
	}
	
	function mouseIsOnRotateAnchor(mouseX, mouseY){
		var result = false;
		
		const anchorIconSize = ANCHOR_POINT_SIZE + (ANCHOR_POINT_SIZE / 3);		
		const anchorX = currentPage.x + currentPage.width + ROTATE_ANCHOR_DISTANCE;
		const anchorY = currentPage.y + (currentPage.height / 2) - (anchorIconSize / 2);	
		
		const padding = 7; 
		
		const pageCenter = { x : currentPage.x + (currentPage.width / 2), y : currentPage.y + (currentPage.height / 2)};
		const mouse = applyRotation({ x : mouseX, y : mouseY}, pageCenter, currentPage.rotation);
		
		// if we're on the green rotate anchor	
		if(mouse.x > anchorX - padding && mouse.x < anchorX + anchorIconSize + padding && 
				mouse.y > anchorY - padding && mouse.y < anchorY + anchorIconSize + padding){
			result = true;
		}
		
		return result;
	}
	
	function mouseIsOnPageEdge(mouseX, mouseY){
		var result = null;
		
		const left = currentPage.x;
		const top = currentPage.y;		
		const right = currentPage.x + currentPage.width;
		const bottom = currentPage.y + currentPage.height;
		
		const allowance = 5;		
		
		if(mouseY < top && mouseY > top - allowance && mouseX > left && mouseX < right){
			// if we're on the top edge
			result = 'top';
		}else if(mouseX > right && mouseX < right + allowance && mouseY > top && mouseY < bottom){
			 // if we're on the right edge
			result = 'right';
		}else if(mouseY > bottom && mouseY < bottom + allowance && mouseX > left && mouseX < right){ 
			// if we're on the bottom edge
			result = 'bottom';
		}else if(mouseX < left && mouseX > left - allowance && mouseY > top && mouseY < bottom){ 
			// if we're on the left edge
			result = 'left';
		}
		
		return result;
	}

	// ---------------------------------------------- INIT METHODS ----------------------------------------------
	function fitCanvasToContainer() {
		// Set the internal size to match
		canvas.width = canvas.offsetWidth;
		canvas.height = canvas.offsetHeight;
		
		offsetX = canvas.getBoundingClientRect().left;
		offsetY = canvas.getBoundingClientRect().top;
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
				rotation : 0,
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
		const min = 0.5;
		
		const unit = (max - min) / zoomLevels;

		$("#btnZoomIn").click(function() {
			if (zoomMultiplier < max) {
				zoomMultiplier = zoomMultiplier + unit;
				console.log(zoomMultiplier);
				resizeViewPort();
				currentPage = loadCurrentPage();
				draw();
			}
		});

		$("#btnZoomOut").click(function() {
			if (zoomMultiplier > min) {
				zoomMultiplier = zoomMultiplier - unit;
				console.log(zoomMultiplier);
				resizeViewPort();
				currentPage = loadCurrentPage();
				draw();
			}
		});
		
		console.log(zoomMultiplier);
	}
	
	// ---------------------------------------------- RESIZE METHODS ----------------------------------------------
	
	function getAspectRatio(device){
		var aspectRatio = 1;
		
		if (device == "kindle") {
			aspectRatio = 1.35074626866;
		}
		
		return aspectRatio;
	}
	
	// gets the viewport height as a percentage of the canvas height
	// zoom multiplier IS factored in
	function getViewPortHeightPercent() {
		const viewPort = $("#workspace #viewPort");
		return (viewPort.height() / viewPort.parent().height()) * 100;
	}

	function resizeViewPort() {
		var overlayGrid = $("#workspace #overlay");

		// get the final height percent and set it
		const heightPercent = viewPortBaseHeightPercent * zoomMultiplier;
		overlayGrid.css("grid-template-rows", "auto " + heightPercent
				+ "% auto");

		// get the height in px and set the width
		const height = $("#workspace #viewPort").height();
		var width = height / ASPECT_RATIO;

		overlayGrid.css("grid-template-columns", "auto " + width + "px auto");
	}

	function resizeCanvas() {
		fitCanvasToContainer();
		
		canvasResizeMultiplier.y = canvas.height / BASE_CANVAS_HEIGHT;
		canvasResizeMultiplier.x = canvas.width / BASE_CANVAS_WIDTH;
		
		currentPage = loadCurrentPage();
		
		resizeViewPort();

		draw();
	}
	
	// ---------------------------------------------- POSITION TRANSLATION METHODS ----------------------------------------------
	
	// basePosition: base coord of page (without any multipliers)
	// isX = if position lies along the horizontal (x) axis or vertical (y) axis
	function getApparentPosition(basePosition, isX){		
		var canvasMid;
		var baseCanvasMid;
		
		if(isX){			
			canvasMid = canvas.width / 2;
			baseCanvasMid = BASE_CANVAS_WIDTH / 2;
		}else{
			canvasMid = canvas.height / 2;
			baseCanvasMid = BASE_CANVAS_HEIGHT / 2;
		}		
		
		// the real distance from the real mid
		const baseDistanceFromMid = basePosition - baseCanvasMid;
		
		// apply the zoom factor and resize factor to the distance from mid 
		// to get the apparent distance
		const distanceFromMid = baseDistanceFromMid * zoomMultiplier * canvasResizeMultiplier.y;
		
		// get the apparent position by going to the 'apparent' canvas mid
		// and moving by the apparent distance
		const position = canvasMid + distanceFromMid;
		
		return position;
	}
	
	// apparentPosition: apparent coord of page (with multipliers applied)
	// isX = if position lies along the horizontal (x) axis or vertical (y) axis
	function getBasePosition(apparentPosition, isX){		
		var canvasMid;
		var baseCanvasMid;
		
		if(isX){			
			canvasMid = canvas.width / 2;
			baseCanvasMid = BASE_CANVAS_WIDTH / 2;
		}else{
			canvasMid = canvas.height / 2;
			baseCanvasMid = BASE_CANVAS_HEIGHT / 2;
		}	
		
		// the apparent distance from the apparent mid
		const apparentDistanceFromMid = apparentPosition - canvasMid;
		
		// un-apply the zoom factor and resize factor from the apparent
		// distance from mid to get the base distance from mid
		const baseDistanceFromMid = apparentDistanceFromMid / (zoomMultiplier * canvasResizeMultiplier.y);
		
		// get the real position by going to the real canvas mid
		// and moving by the real distance
		const position = baseCanvasMid + baseDistanceFromMid;
		
		return position;
	}
	
	// loads current page's graphical representation and applies
	// workspace multipliers to it
	function loadCurrentPage(){
		const currentPageRaw = workspaceData[currentPageNumber];		
		
		var result = {
				x : getApparentPosition(currentPageRaw.x, true),
				y : getApparentPosition(currentPageRaw.y, false),
				width : currentPageRaw.width * zoomMultiplier * canvasResizeMultiplier.y,
				height : currentPageRaw.height * zoomMultiplier * canvasResizeMultiplier.y,
				rotation : currentPageRaw.rotation,
				image : currentPageRaw.image,
				isDragging : currentPageRaw.isDragging
		};
		
		return result;
	}
	
	// ---------------------------------------------- DEBUG METHODS ----------------------------------------------
	
	function refreshDebugInfo(){
		$("#pageX").html("page x: " + currentPage.x);
		$("#pageY").html("page y: " + currentPage.y);
		$("#realPageX").html("real page x: " + workspaceData[currentPageNumber].x);
		$("#realPageY").html("real page y: " + workspaceData[currentPageNumber].y);
		$("#zoom").html("zoom: " + zoomMultiplier);
		$("#resizeX").html("resize factor x: " + canvasResizeMultiplier.x);
		$("#resizeY").html("resize factor y: " + canvasResizeMultiplier.y);
		$("#canvasWidth").html("canvas width: " + canvas.width);
		$("#canvasHeight").html("canvas height: " + canvas.height);
		
		if($("#canvasBaseWidth").html() == ''){
			 $("#canvasBaseWidth").html("canvas base width: " + BASE_CANVAS_WIDTH);
			 $("#canvasBaseHeight").html("canvas base height: " + BASE_CANVAS_HEIGHT);
		}
		
		if($("#lblMouseCoords").html() == ''){
			$("#lblMouseCoords").html('x: N/A, y: N/A');
			$("#lblMouseCoords2").html("x: N/A - N/A");
			$("#lblMouseCoords3").html("y: N/A - N/A");
		}
	}
	
	function refreshMousePosition(mouseX, mouseY, clientX, clientY, offsetX, offsetY){
		$("#lblMouseCoords").html('x: ' + mouseX + ', y: ' + mouseY);
		$("#lblMouseCoords2").html("x: " + clientX + " - " + offsetX);
		$("#lblMouseCoords3").html("y: " + clientY + " - " + offsetY);
	}
});