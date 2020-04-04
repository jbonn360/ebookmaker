$(function() {
	const DEVICE = "kindle";
	const canvas = document.getElementById('canvas');
	const ctx = canvas.getContext('2d');
	// holds data about all transformations done to each page
	const workspaceData = [];	

	fitToContainer(canvas);

	// canvas properties
	var BB = canvas.getBoundingClientRect();
	var offsetX = BB.left;
	var offsetY = BB.top;
	var WIDTH = canvas.width;
	var HEIGHT = canvas.height;

	// drag related variable
	var dragok = false;

	// page spawn properties
	var startX = 150;
	var startY = 100;
	var startWidth = 450;
	var startHeight = 500;

	// initialising components
	sizeViewPort();
	// initWorkspaceElement();
	initScrollBar();
	initWorkspaceData();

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

	function fitToContainer(canvas) {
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
		for (var i = 0; i < pageImageData.length; i++) {
			workspaceData[i] = {
				x : startX,
				y : startY,
				width : startWidth,
				height : startHeight,
				image : new Image(startWidth, startHeight),
				isDragging : false
			};
			workspaceData[i].image.src = pageImageData[i];
		}
	}

	function sizeViewPort() {
		var aspectRatio = -1;

		if (DEVICE == "kindle") {
			aspectRatio = 1.35074626866;
		} else {
			aspectRatio = 1;
		}

		const viewPortHeight = $("#workspace #viewPort").height();
		var viewPortWidth = viewPortHeight / aspectRatio;

		$("#workspace #overlay").css("grid-template-columns",
				"auto " + viewPortWidth + "px auto");
		// $("#workspace #viewPort").width(viewPortWidth);

	}

	function resizeCanvas() {
		fitToContainer(canvas);
		sizeViewPort();
		draw();
	}

	// function initWorkspaceElement() {
	// $(window).resize(function() {
	// fitToContainer(canvas);
	// });
	// }
});