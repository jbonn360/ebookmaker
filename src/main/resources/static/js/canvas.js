$(function() {
	const canvas = document.getElementById('canvas');
	const ctx = canvas.getContext('2d');

	// console.log(pagesData.length);
	console.log(curPage);

	fitToContainer(canvas);
	initScrollBar();

	var BB = canvas.getBoundingClientRect();
	var offsetX = BB.left;
	var offsetY = BB.top;
	var WIDTH = canvas.width;
	var HEIGHT = canvas.height;

	// drag related variables
	var dragok = false;
	var startX;
	var startY;

	// init the current page being worked on
	var page = {
		x : 150,
		y : 100,
		width : 450,
		height : 500,
		image : new Image(450, 500),
		isDragging : false
	};
	// setting page image base64 data
	page.image.src = wsData[curPage].imgData;
	// page.image.onMouseOver="this.style.cursor='pointer'";

	// listen for mouse events
	canvas.onmousedown = myDown;
	canvas.onmouseup = myUp;
	canvas.onmousemove = myMove;

	// call to draw the scene
	draw();

	// clear the canvas
	function clear() {
		ctx.clearRect(0, 0, WIDTH, HEIGHT);
	}

	// redraw the scene
	function draw() {
		clear();

		// redraw page
		if (!page.image.naturalWidth) {
			page.image.onload = function() {
				ctx.drawImage(page.image, page.x, page.y, page.width,
						page.height);
			};
		} else {
			ctx.drawImage(page.image, page.x, page.y, page.width,
					page.height);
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
		if (mx > page.x && mx < page.x + page.width && my > page.y
				&& my < page.y + page.height) {
			// if yes, set that rects isDragging=true
			dragok = true;
			page.isDragging = true;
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

		// raise 'dragging' flag
		page.isDragging = false;
	}

	// handle mouse moves
	function myMove(e) {
		// get the current mouse position
		var mx = parseInt(e.clientX - offsetX);
		var my = parseInt(e.clientY - offsetY);
		
		// if mouse is over page
		if((mx >= page.x && mx <= (page.x + page.width)) && 
				(my >= page.y && my <= (page.y + page.height))){
			if(canvas.style.cursor !== 'move'){
				canvas.style.cursor = 'move';
			}
		}else{
			if(canvas.style.cursor !== 'default'){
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
			if (page.isDragging) {
				page.x += dx;
				page.y += dy;
			}

			// redraw the scene with the new rect positions
			draw();

			// reset the starting mouse position for the next mousemove
			startX = mx;
			startY = my;
		}
	}

	function fitToContainer(canvas) {
		// Set the internal size to match
		canvas.width = canvas.offsetWidth;
		canvas.height = canvas.offsetHeight;
	}
	
	function initScrollBar(){
		$("#scroll img").click(function() {
			var id = $(this).attr('id');
			curPage = id.replace('page', '');
			draw();
		});
	}
});