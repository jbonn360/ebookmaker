$(function() {
	const DEBUG = true;
	const DEVICE = "kindle";
	const ASPECT_RATIO = getAspectRatio(DEVICE);	
	const canvas = document.getElementById('canvas');
	const ctx = canvas.getContext('2d');
	
	// holds data about all transformations done to each page
	const workspaceData = [];

	// MUST be called before anything involving canvas width/height
	fitCanvasToContainer();
	
	// MUST come after fitting the canvas
	const BASE_CANVAS_WIDTH = canvas.width;
	const BASE_CANVAS_HEIGHT = canvas.height;	
	
	// rotate and resize grab points
	const ANCHOR_POINTS = [];
	const ANCHOR_POINT_SIZE = 10;
	const ROTATE_ANCHOR_DISTANCE = 65;
		
	const RESIZE_ICON_CORNER = new Image();	
	const RESIZE_ICON_SIDE = new Image();	
	const ROTATE_ICON = new Image();
	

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
	var resizing = null;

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
	initAnchorIcons();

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
		cacheDrawAnchorPoints();		
	}
	
	function cacheDrawAnchorPoints(){
		// draw the current page image - uses image caching to increase efficiency
		// not using cacheDrawImage() below as we need to draw the same image multiple times
		// and that method does not support this
		if (!RESIZE_ICON_CORNER.naturalWidth 
				&& !RESIZE_ICON_SIDE.naturalWidth 
					&& !ROTATE_ICON.naturalWidth) {
			RESIZE_ICON_CORNER.onload = RESIZE_ICON_SIDE.onload = ROTATE_ICON.onload = 
				function() { drawAnchorPoints(); };
		} else {
			drawAnchorPoints();
		}
	}
	
	// anchor grab points icons for resize
	function drawAnchorPoints(){
		const pageWidthHalf = currentPage.width / 2;
		const pageHeightHalf = currentPage.height / 2;
		const pageCenter = {x: currentPage.x + pageWidthHalf, y: currentPage.y + pageHeightHalf};
		
		const invertedRotation = 360 - currentPage.rotation;
		
		var rotatedPosition;
		
		//clearing array of points
		ANCHOR_POINTS.length = 0;
		
		//rotate
		ANCHOR_POINTS.push({
			id: 'r',
			img: ROTATE_ICON, 
			x: currentPage.x + currentPage.width + ROTATE_ANCHOR_DISTANCE, 
			y: currentPage.y + pageHeightHalf});
		
		// _______________________________________ TOP _________________________________________
		//top left
		ANCHOR_POINTS.push({
			id: 'tl',
			img: RESIZE_ICON_CORNER, 
			x: currentPage.x, 
			y: currentPage.y});
	
		// top right
		ANCHOR_POINTS.push({
			id: 'tr',
			img: RESIZE_ICON_CORNER, 
			x: currentPage.x + currentPage.width, 
			y: currentPage.y});
		
		// top center
		ANCHOR_POINTS.push({
			id: 'tm',
			img: RESIZE_ICON_SIDE, 
			x: currentPage.x + pageWidthHalf, 
			y: currentPage.y});
		
		// _______________________________________ MID _________________________________________
		// mid left
		ANCHOR_POINTS.push({
			id: 'ml',
			img: RESIZE_ICON_SIDE, 
			x: currentPage.x, 
			y: currentPage.y + pageHeightHalf});
		
		// mid right
		ANCHOR_POINTS.push({
			id: 'mr',
			img: RESIZE_ICON_SIDE, 
			x: currentPage.x + currentPage.width, 
			y: currentPage.y + pageHeightHalf});	
		
		
		// _______________________________________ BOTTOM _________________________________________
		// bottom left
		ANCHOR_POINTS.push({
			id: 'bl',
			img: RESIZE_ICON_CORNER, 
			x: currentPage.x, 
			y: currentPage.y + currentPage.height});
		
		// bottom right	
		ANCHOR_POINTS.push({
			id: 'br',
			img: RESIZE_ICON_CORNER, 
			x: currentPage.x + currentPage.width, 
			y: currentPage.y + currentPage.height});
		
		// bottom mid
		ANCHOR_POINTS.push({
			id: 'bm',
			img: RESIZE_ICON_SIDE, 
			x: currentPage.x + pageWidthHalf, 
			y: currentPage.y + currentPage.height});
		// _________________________________________________________________________________________
		
		
		ANCHOR_POINTS.push({
			id: 'c',
			img: ROTATE_ICON, 
			x: currentPage.x + pageWidthHalf, 
			y: currentPage.y + pageHeightHalf});
		
		ANCHOR_POINTS.push({
			id: 'c',
			img: ROTATE_ICON, 
			x: currentPage.x + pageWidthHalf, 
			y: currentPage.y + pageHeightHalf});
		
		// drawing all anchor points in array
		for(var i = 0; i < ANCHOR_POINTS.length; i++){
			const currentAnchor = ANCHOR_POINTS[i];
			const rotatedPosition = applyRotation({x: currentAnchor.x, y: currentAnchor.y}, pageCenter, invertedRotation);
			
			var iconSize = ANCHOR_POINT_SIZE;		
			var iconSizeHalf = ANCHOR_POINT_SIZE / 2;
			
			// if this is the rotate anchor
			// we need to make up for a rotated square appearing smaller
			if(currentAnchor.id == 'r'){
				iconSize *= 1.3;
				iconSizeHalf = iconSize / 2;
			}						
			
			// catering for the icon width and height AFTER the rotation
			currentAnchor.x = rotatedPosition.x - iconSizeHalf;
			currentAnchor.y = rotatedPosition.y - iconSizeHalf;
			
			drawImage(currentAnchor.img, currentAnchor.x, currentAnchor.y, iconSize, iconSize, currentPage.rotation);
			
			ANCHOR_POINTS[i] = currentAnchor;
		}
		
		drawImage(ROTATE_ICON, currentPage.x, currentPage.y, iconSize, iconSize, 0);
	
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
		
		const mouseOnAnchor = mouseIsOnAnchor(mx, my);
		if(mouseOnAnchor){
			dragok = true;
			if (mouseOnAnchor == 'r')
				// rotating				
				rotating = true;
			else
				// resizing
				resizing = mouseOnAnchor;			
		}
		else if (mouseIsOnPage(mx, my)) {
			// moving
			dragok = true;
			currentPage.isDragging = true;
		} 
		
		// save the current mouse position
		mouseDragStart.x = mx;
		mouseDragStart.y = my;
	}

	// handle mouse moves
	function myMove(e) {		
		if(DEBUG)
			refreshMousePosition(mouseDragStart.x, mouseDragStart.y, e.clientX, e.clientY, offsetX, offsetY);
		
		// get the current mouse position
		const mousePosition = {
				x : parseInt(e.clientX - offsetX), 
				y : parseInt(e.clientY - offsetY)
		};
		
		// calculate the distance the mouse has moved
		// since the last mousemove
		const distanceMoved = {
				x : mousePosition.x - mouseDragStart.x,
				y : mousePosition.y - mouseDragStart.y
		}
		
		// change the cursor image if necessary
		handleMouseCursor(mousePosition.x, mousePosition.y);

		// if we're dragging anything...
		if (dragok) {
			// tell the browser we're handling this mouse event
			e.preventDefault();
			e.stopPropagation();

			// move page by the distance the mouse has moved
			// since the last mousemove
			if (currentPage.isDragging) {	
				// add distance to current locations
				currentPage.x += distanceMoved.x;
				currentPage.y += distanceMoved.y;
			} else if (rotating){
				// page center will be the axis of rotation
				const pageCenter = 
					{x : currentPage.x + (currentPage.width / 2), 
						y : currentPage.y + (currentPage.height / 2)};
				
				// the starting and the current angle of the mouse to the page center
				const startAngle = getAngleToCenter(mouseDragStart, pageCenter);
				const currentAngle = getAngleToCenter(mousePosition, pageCenter);
				
				// the difference in the angles
				var angleChange = currentAngle - startAngle;		
				
				
				// add the angle change to the current angle 
				// (uses same premise as drag above)				
				var rotation = currentPage.rotation + angleChange;
				
				// correct the issue of having a negative rotation when 
				// startAngle is a rotation ahead of currentAngle
				if(rotation < 0)
					rotation += 360;
				
				// keep it capped to 360
				currentPage.rotation = rotation % 360;
			} else if (resizing != null){
				handleResize(resizing, distanceMoved);
			}

			// redraw the scene with the new rect positions
			draw();

			// reset the starting mouse position for the next mousemove
			mouseDragStart.x = mousePosition.x;
			mouseDragStart.y = mousePosition.y;
		} 		
	}
	
	function handleResize(resizePoint, mouseDistanceMoved){	
		if(resizePoint == 'tl'){
			currentPage.width -= mouseDistanceMoved.x;
			currentPage.height -= mouseDistanceMoved.y;	
			currentPage.x += mouseDistanceMoved.x;
			currentPage.y += mouseDistanceMoved.y;					
		}
		if(resizePoint == 'tm'){
			currentPage.height -= mouseDistanceMoved.y;	
			currentPage.y += mouseDistanceMoved.y;
		}
		if(resizePoint == 'tr'){
			currentPage.width += mouseDistanceMoved.x;
			currentPage.height -= mouseDistanceMoved.y;	
			currentPage.y += mouseDistanceMoved.y;
		}
		
		if(resizePoint == 'mr'){		
			//currentPage.width += mouseDistanceMoved.x;	
			
			//var xAdjustment = Math.cos(currentPage.rotation) * (mouseDistanceMoved.x/2);
			//var yAdjustment = Math.sin(currentPage.rotation) * (mouseDistanceMoved.x/2);
					
			//currentPage.x += xAdjustment;
			//currentPage.y -= yAdjustment;
			
			//console.log(currentPage.rotation);
			//console.log(xAdjustment);
			//console.log(yAdjustment);
			
			//var widthAdded = (mouseDistanceMoved.x) / Math.cos(currentPage.rotation);
			//var yAdjustment = (mouseDistanceMoved.x) * Math.tan(currentPage.rotation);
			
			//console.log(widthAdded);
			//console.log(currentPage.rotation);
			//console.log(mouseDistanceMoved.x);
			//console.log(widthAdded);
			
			//currentPage.width += widthAdded;		
			
			//currentPage.x -= mouseDistanceMoved.x;
			//currentPage.y -= yAdjustment;
			
			currentPage.width += mouseDistanceMoved.x;
			
			//console.log('cos('+currentPage.rotation+'): ' + Math.cos(currentPage.rotation));
			
			//var yAdjustment = Math.cos(currentPage.rotation) * mouseDistanceMoved.x;
			
			var yAdjustment = Math.sin(currentPage.rotation) * mouseDistanceMoved.x;
			//var yAdjustment = 0;
			
			console.log('Math.sin('+currentPage.rotation+'): ' + Math.sin(currentPage.rotation));
			
			currentPage.y += yAdjustment;

		}	
		if(resizePoint == 'ml'){
			currentPage.width -= mouseDistanceMoved.x;
			currentPage.x += mouseDistanceMoved.x;
		}
		
		if(resizePoint == 'bl'){
			currentPage.width -= mouseDistanceMoved.x;
			currentPage.height += mouseDistanceMoved.y;	
			currentPage.x += mouseDistanceMoved.x;	
		}
		if(resizePoint == 'bm'){
			currentPage.height += mouseDistanceMoved.y;	
		}
		if(resizePoint == 'br'){
			currentPage.width += mouseDistanceMoved.x;
			currentPage.height += mouseDistanceMoved.y;	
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
		} else if (resizing != null){
			resizing = null;
			// get the REAL width and height
			workspaceData[currentPageNumber].width = currentPage.width / zoomMultiplier / canvasResizeMultiplier.y;
			workspaceData[currentPageNumber].height = currentPage.height / zoomMultiplier / canvasResizeMultiplier.y;
		}
	}
	
	function handleMouseCursor(mouseX, mouseY){	
		const onPageAnchor = mouseIsOnAnchor(mouseX, mouseY);
		
		var cursorName = 'default';
				
		if(onPageAnchor){			
			// rotating
			if(onPageAnchor == 'r'){				
				if(dragok)
					// if mouse is over page rotate anchor change cursor
					cursorName = 'grabbing';	
				else
					// if mouse is over page rotate anchor change cursor
					cursorName = 'grab';					
			}else{
				var rotateCursor = false;
				
				// if page has been rotated more than 45 deg and less than 135
				if((currentPage.rotation > 45 && currentPage.rotation < 135) ||
						(currentPage.rotation > 225 && currentPage.rotation < 315)){
					rotateCursor = true;					
				}			
				
				// resizing
				if(onPageAnchor == 'tl')
					cursorName = (rotateCursor ? 'ne-resize' : 'nw-resize');
				else if (onPageAnchor == 'br')
					cursorName = (rotateCursor ? 'sw-resize' : 'se-resize');
				else if (onPageAnchor == 'tr')
					cursorName = (rotateCursor ? 'se-resize' : 'ne-resize');
				else if (onPageAnchor == 'bl')
					cursorName = (rotateCursor ? 'nw-resize' : 'sw-resize');
				else if (onPageAnchor == 'tm')
					cursorName = (rotateCursor ? 'e-resize' : 'n-resize');					
				else if (onPageAnchor == 'bm')
					cursorName = (rotateCursor ? 'w-resize' : 's-resize');
				else if (onPageAnchor == 'ml')
					cursorName = (rotateCursor ? 'n-resize' : 'w-resize');
				else if (onPageAnchor == 'mr')
					cursorName = (rotateCursor ? 's-resize' : 'e-resize');
			}
		}
		else if (mouseIsOnPage(mouseX, mouseY)) {
			// if mouse is over page change cursor
			cursorName = 'move';		
		}	
		
		// setting cursor icon
		if(canvas.style.cursor != cursorName)
			canvas.style.cursor = cursorName;	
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
	
	function mouseIsOnAnchor(mouseX, mouseY){
		var allowance = 5;		
		
		// checking if we're on any of the resize anchor points
		for(var i = 0; i < ANCHOR_POINTS.length; i++){
			var currentAnchor = ANCHOR_POINTS[i];
			
			if(currentAnchor.id == 'r')
				allowance *= 1.3;
			
			if(mouseX > currentAnchor.x - allowance && mouseX < currentAnchor.x + ANCHOR_POINT_SIZE + allowance){
				if(mouseY > currentAnchor.y - allowance && mouseY < currentAnchor.y + ANCHOR_POINT_SIZE + allowance){
					return currentAnchor.id;
				}
			}
		}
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
				resizeViewPort();
				currentPage = loadCurrentPage();
				draw();
			}
		});

		$("#btnZoomOut").click(function() {
			if (zoomMultiplier > min) {
				zoomMultiplier = zoomMultiplier - unit;
				resizeViewPort();
				currentPage = loadCurrentPage();
				draw();
			}
		});
	}
	
	function initAnchorIcons(){
		RESIZE_ICON_CORNER.src = './img/Ellipse 8@2x.png';
		RESIZE_ICON_SIDE.src = './img/Rectangle 18@2x.png';
		ROTATE_ICON.src = './img/Rectangle 19@2x.png';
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
		$("#pageRotation").html("page rotation: " + currentPage.rotation);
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