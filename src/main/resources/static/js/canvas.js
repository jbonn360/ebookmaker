$(function() {
	const DEVICE = "kindle";
	const canvas = document.getElementById('canvas');
	const ctx = canvas.getContext('2d');
	// holds data about all transformations done to each page
	const workspaceData = [];

	fitToContainer();

	// canvas properties
	var BB = canvas.getBoundingClientRect();
	var offsetX = BB.left;
	var offsetY = BB.top;
	var WIDTH = canvas.width;
	var HEIGHT = canvas.height;

	// drag related variables
	var dragok = false;

	// page spawn properties
	var startX = 150;
	var startY = 100;
	var startHeight = 350;

	// zoom related variables
	var zoom = 1;
	var viewPortBaseHeightPercent = getViewPortHeightPercent();

	// initialising components
	resizeViewPort();
	initScrollBar();
	initWorkspaceData();
	initZoomControls();

	// has another page been selected?
	var pageChanged = true;

	// the currently selected page
	var currentPageNumber = 0;

	// container that handles current page graphic image
	var currentPage = workspaceData[0];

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
		ctx.clearRect(0, 0, WIDTH, HEIGHT);
	}

	// redraw the scene
	function draw() {
		clear();

		// if the selected page has changed
		if (pageChanged) {
			currentPage = workspaceData[currentPageNumber];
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
		// console.log("myDown");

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
		// console.log("myUp");

		// tell the browser we're handling this mouse event
		e.preventDefault();
		e.stopPropagation();

		// clear all the dragging flags
		dragok = false;

		// stop dragging
		currentPage.isDragging = false;
	}

	// handle mouse moves
	function myMove(e) {
		// console.log("myMove");

		// get the current mouse position
		var mx = parseInt(e.clientX - offsetX);
		var my = parseInt(e.clientY - offsetY);

		// if mouse is over page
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

		// update the workspace data
		workspaceData[currentPageNumber] = currentPage;
	}

	function fitToContainer() {
		// Set the internal size to match
		canvas.width = canvas.offsetWidth;
		canvas.height = canvas.offsetHeight;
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
		const heightPercent = viewPortBaseHeightPercent * zoom;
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
		repositionPage(oldWidth, oldHeight);
		resizePage(oldHeight);
		resizeViewPort();

		draw();
	}

	function repositionPage(canvasOldWidth, canvasOldHeight) {
		var oldMidX = canvasOldWidth / 2;
		var newMidX = canvas.width / 2;

		var resizeRatioY = canvas.height / canvasOldHeight;

		currentPage.x = currentPage.image.x = newMidX
				- (oldMidX - currentPage.x);

		currentPage.y = currentPage.image.y = currentPage.y * resizeRatioY;
	}

	function resizePage(canvasOldHeight) {
		// change page height and width to stay to scale while maintaining the
		// aspect ratio of the page image
		var naturalAspectRatio = currentPage.image.naturalHeight
				/ currentPage.image.naturalWidth;
		var oldWidth = currentPage.width;

		currentPage.height = currentPage.image.height = currentPage.height
				* (canvas.height / canvasOldHeight);

		currentPage.width = currentPage.image.width = currentPage.height
				/ naturalAspectRatio;

		// reposition on the X to keep page in the middle, as its width has
		// changed. I.E, keep it looking like the shrinking and expanding is
		// happening from the middle of the canvas
		var canvasMid = canvas.width / 2;
		var resizeRatio = currentPage.width / oldWidth;
		var distanceFromMid = currentPage.x - canvasMid;
		var newDistanceFromMid = distanceFromMid * resizeRatio;

		currentPage.x = currentPage.x + (newDistanceFromMid - distanceFromMid);
	}

	function initZoomControls() {
		const zoomUnit = 0.2;

		$("#btnZoomIn").click(function() {
			if (zoom < 1) {
				zoom = zoom + zoomUnit;
				resizeViewPort();
			}
		});

		$("#btnZoomOut").click(function() {
			if (zoom > 0.5) {
				zoom = zoom - zoomUnit;
				resizeViewPort();
			}
		});

	}

	function getViewPortHeightPercent() {
		const viewPort = $("#workspace #viewPort");
		return (viewPort.height() / viewPort.parent().height()) * 100;
	}
});