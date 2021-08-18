$(function() {
	// Used for debug
	//TouchEmulator();

	// // ------------------------------------------------ INIT VARIABLES -----------------------------------------------------------------
	const ORANGE_COLOUR = "#F78536";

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
	var startHeight = (72 / 100) * BASE_STAGE_HEIGHT;
	var startX = (BASE_STAGE_WIDTH / 2) - ((startHeight / ASPECT_RATIO) / 2);
	var startY = (BASE_STAGE_HEIGHT / 2) - (startHeight / 2);

	// index of the overlaid pages object should be at end of array
	const OVERLAID_OBJECT_INDEX = pageImageData.length;
	// holds data about all transformations done to each page

	const WORKBENCH_DATA = initWorkbenchData();

	// the currently selected page number
	var currentPageNumber = 0;
	var currentCropNumber = 0;

	// konva image object that will hold all the page preview data. it'll be added to the 
	// anchor layer with its opacity set to 0 as we want the anchors to show on top of the
	// viewport layer but we want the page image to appear below the layer. we do this by cloning 
	// the invisible object to a back layer, making it visible, and keeping its transformations in sync.
	var currentPage = initPageObject();

	var submittingForm = false;
	var workbenchStateChanged = false;

	// these must come AFTER page init
	initAnchorLayer();		// top most layer - anchors here
	initPageLayer();		// page layer - page image here
	initViewPortLayer();	// middle layer - view port overlay here	 	
	initTransformer();
	setLayersZIndex();
	initTouchGestures();

	// used to store initial viewport location just in case a window resize occurrs
	// and viewport values change. will be sent to the server when the save button is clicked
	// must come after viewport layer initialisation, obviously
	const BASE_VIEW_PORT = getViewPort();

	initScrollBar();
	initPreviewSelect();
	initZoomControls();
	initCropControls();
	initTrashButton();
	initResetButton();
	initSaveButton();
	initAreYouSurePrompt();
	initProgressUpdateChecker();

	checkForSavedProgress();

	goToCrop(currentCropNumber);

	//counter to keep track of the amount of high detail images
	var DETAILED_IMG_LOADED = 0;

	loadPageImagesDetailed(5);

	stage.findOne(pageLayerSelector).draw(); +
		stage.findOne(anchorLayerSelector).draw();

	// ------------------------------------------------- EVENT BINDING -----------------------------------------------------------

	window.addEventListener('resize', resizeStage, true);

	function loadPageImagesDetailed(chunkSize) {
		// code called by setTimeout runs after all other code has run
		setTimeout(function() {
			// getting clear page images for the page-by-page workbench mode
			const pageCount = WORKBENCH_DATA.length - 1;
			var lastChunkRequest = false;

			for (var i = 0; i < pageCount; i += chunkSize) {
				var pageFrom = i + 1;
				var pageTo = i + chunkSize;

				// double whammy to check if this is the last iteration
				// >= not needed for first line but needed for second
				if (pageTo >= pageCount) {
					pageTo = pageCount;
					lastChunkRequest = true;
				}

				getClearPageImages(pageFrom, pageTo, lastChunkRequest);
			}
		}, 0);
	}

	function getClearPageImages(pageFrom, pageTo, lastChunkRequest) {
		$.get('/getClearPages', { pageFrom: pageFrom, pageTo: pageTo }, function(data) {
			for (var i = 0; i < data.length; i++) {
				//change the actual workbench array
				const index = pageFrom - 1 + i;
				WORKBENCH_DATA[index].image.src = data[i];

				// refresh the workbench area if needed
				if (index == currentPageNumber)
					refreshCurrentPage();

				// change the page image icon in the scroll bar
				$('#page' + index).attr('src', data[i]);

				// increment amount of loaded details images
				DETAILED_IMG_LOADED++;
			}

			// if all other clear images have fully loaded
			// (and hence have been updated in the backend) 
			// get the overlaid pages image
			if (DETAILED_IMG_LOADED >= WORKBENCH_DATA.length - 1) {
				getClearPagesOverlaid();
			}

			refreshCurrentPage();
		});
	}

	function getClearPagesOverlaid() {
		// getting clear pages image for the overlaid workbench mode
		$.get('/getClearOverlaid', function(data) {

			WORKBENCH_DATA[OVERLAID_OBJECT_INDEX].image.src = data;
			refreshCurrentPage();
			$('#overlaidPages img').attr('src', data);
			$('#loadSpinner').css('visibility', 'hidden');
		});
	}

	function initAreYouSurePrompt() {
		window.addEventListener("beforeunload", function(e) {
			if (submittingForm) {
				submittingForm = false;
				return undefined;
			}

			saveWorkbenchProgress();

			var confirmationMessage = 'Are you sure you\'d like to leave? Your ' +
				'most recent changes may not be saved.';

			(e || window.event).returnValue = confirmationMessage; //Gecko + IE
			return confirmationMessage; //Gecko + Webkit, Safari, Chrome etc.
		});
	}

	// --------------------------------------------------- KONVA INIT --------------------------------------------------------------

	function initStage() {
		// init the stage inside the parent canvas
		var result = new Konva.Stage({
			height: parentContainer.height(),
			width: parentContainer.width(),
			container: "konvaContainer",
		});

		return result;
	}

	function initAnchorLayer() {
		var layer = new Konva.Layer({
			id: anchorLayerSelector.slice(1),
		});
		layer.add(currentPage);

		stage.add(layer);
	}

	function initViewPortLayer() {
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

	function initPageLayer() {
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

	function initBackgroundLayer(bgRect) {
		var layer = new Konva.Layer({
			id: backGroundLayerSelector.slice(1),
		});

		layer.add(bgRect);

		stage.add(layer);
	}

	function initPageObject() {
		var pageObject = new Konva.Image({
			id: pageSelector.slice(1),
			draggable: true,
			opacity: 0, // set opacity to 0 as we don't want this (front) page showing
		});

		pageObject.on('mouseenter', function() {
			stage.container().style.cursor = 'move';
		});

		pageObject.on('mouseleave', function() {
			stage.container().style.cursor = 'default';
		});

		pageObject.on('mouseup touchend', function() {
			WORKBENCH_DATA[currentPageNumber].crops[currentCropNumber].x = pageObject.x();
			WORKBENCH_DATA[currentPageNumber].crops[currentCropNumber].y = pageObject.y();
			workbenchStateChanged = true;
		});

		pageObject.on('rotationChange', function() {
			WORKBENCH_DATA[currentPageNumber].crops[currentCropNumber].x = pageObject.x();
			WORKBENCH_DATA[currentPageNumber].crops[currentCropNumber].y = pageObject.y();
			WORKBENCH_DATA[currentPageNumber].crops[currentCropNumber].rotation = pageObject.rotation();
			workbenchStateChanged = true;
		});

		pageObject.on('scaleXChange', function() {
			WORKBENCH_DATA[currentPageNumber].crops[currentCropNumber].x = pageObject.x();
			WORKBENCH_DATA[currentPageNumber].crops[currentCropNumber].y = pageObject.y();
			WORKBENCH_DATA[currentPageNumber].crops[currentCropNumber].scaleX = pageObject.scaleX();
			workbenchStateChanged = true;
		});

		pageObject.on('scaleYChange', function() {
			WORKBENCH_DATA[currentPageNumber].crops[currentCropNumber].x = pageObject.x();
			WORKBENCH_DATA[currentPageNumber].crops[currentCropNumber].y = pageObject.y();
			WORKBENCH_DATA[currentPageNumber].crops[currentCropNumber].scaleY = pageObject.scaleY();
			workbenchStateChanged = true;
		});

		pageObject = loadCurrentPageObject(pageObject);

		return pageObject;
	}

	// initialises special gesture events on Konva object using a modded HammerJS script
	function initTouchGestures() {
		Konva.hitOnDragEnabled = true;
		Konva.captureTouchEventsEnabled = true;

		// attach modified version of Hammer.js "domEvents" property will allow 
		// triggering events on group instead of "hammertime" instance
		var hammertime = new Hammer(currentPage, { domEvents: true });

		// add rotate gesture
		hammertime.get('rotate').set({ enable: true });

		var transformer = stage.findOne(anchorLayerSelector).findOne(transformerSelector);

		//from: https://konvajs.org/docs/sandbox/Gestures.html
		var oldRotation = 0;
		var startScale = { x: 0, y: 0 };

		currentPage.on('rotatestart', function(ev) {
			oldRotation = ev.evt.gesture.rotation;
			startScale = { x: currentPage.scaleX(), y: currentPage.scaleY() };
			currentPage.stopDrag();
			currentPage.draggable(false);
		});

		currentPage.on('rotate', (ev) => {
			// if this input is of type 4 (INPUT_END), don't acknowledge it
			// as it will return a 180 deg rotation vector, messing it up
			// docs here: https://hammerjs.github.io/api/#event-object
			if (ev.evt.gesture.eventType === 4)
				return;

			// rotation
			var delta = oldRotation - ev.evt.gesture.rotation;

			// rotate the page by the difference between 
			// old rotation and current rotation degrees			
			rotateNode(currentPage, -delta);

			// update the "old" rotation value
			oldRotation = ev.evt.gesture.rotation;

			// pinch zoom
			currentPage.scaleX(startScale.x * ev.evt.gesture.scale);
			currentPage.scaleY(startScale.y * ev.evt.gesture.scale);

			//updating transformer
			transformer.nodes([currentPage]);

			//updating all layers
			stage.batchDraw();
		});

		currentPage.on('rotateend rotatecancel', () => {
			currentPage.draggable(true);
			workbenchStateChanged = true;
		});
	}

	// sends log messages from frontend to backend for viewing on server
	function serverLog(msg) {
		var m = new Date();
		var timeStamp = (m.getUTCHours() + 2) + ":" + m.getUTCMinutes() + ":"
			+ m.getUTCSeconds() + ":" + m.getUTCMilliseconds();
		var log = timeStamp + ': ' + msg;

		$.post('/workbench/log', log);
	}

	// rotates a Konva node by the specified degrees (this case, the page preview) 
	//without messing with offsets
	function rotateNode(node, deg) {
		const degToRad = Math.PI / 180;

		// turning incremental degrees into absolute degrees
		deg = deg + node.rotation();

		const rotatePoint = ({ x, y }, deg) => {
			const rcos = Math.cos(deg * degToRad), rsin = Math.sin(deg * degToRad)
			return { x: x * rcos - y * rsin, y: y * rcos + x * rsin }
		}

		//current rotation origin (0, 0) relative to desired origin - center (node.width()/2, node.height()/2)		
		const topLeft = { x: -node.width() / 2, y: -node.height() / 2 };
		const current = rotatePoint(topLeft, node.rotation());
		const rotated = rotatePoint(topLeft, deg);
		const dx = rotated.x - current.x, dy = rotated.y - current.y;

		node.rotation(deg);
		node.x(node.x() + dx);
		node.y(node.y() + dy);
	}

	// set the depth order of the layers
	function setLayersZIndex() {
		stage.findOne(backGroundLayerSelector).zIndex(0);
		stage.findOne(pageLayerSelector).zIndex(1);
		stage.findOne(viewPortLayerSelector).zIndex(2);
		stage.findOne(anchorLayerSelector).zIndex(3);
	}

	function initTransformer() {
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
		$("#page0").parent().css("background-color", ORANGE_COLOUR);

		$("#scroll .scrollPageContainer").click(function() {
			saveWorkbenchProgress();

			var previewMode = $("#previewSelect").val();

			if (previewMode === "Page-by-page") {
				//highlighting the newly selected page in the scroll bar
				$("#scroll .scrollPageContainer").css("background-color", "transparent");
				$(this).css("background-color", ORANGE_COLOUR);

				// switching to the new page
				var id = $(this).find('img').attr('id');
				var newPageIndex = Number(id.replace('page', ''));
				switchToNewPage(newPageIndex);
			}
		});
	}

	function initProgressUpdateChecker() {
		window.setInterval(function() {
			if (workbenchStateChanged) {
				console.log('workbench state was changed, saving changes...');
				saveWorkbenchProgress();
			} else {
				console.log('workbench state was NOT changed');
			}
		}, 10000);
	}

	function switchToNewPage(pageIndex) {
		currentPageNumber = pageIndex;
		goToCrop(0);
		updateCropControls();
		refreshCurrentPage();
	}

	function initPreviewSelect() {
		var previewSelect = $("#previewSelect");
		previewSelect.val('Page-by-page').change();

		previewSelect.change(function() {
			var previewMode = $("#previewSelect").val();

			var individualPagesScrollContainer = $("#pagesImages");
			var overlaidImagePreview = $("#overlaidPages");
			var newPageIndex = -1;

			if (previewMode === "Overlaid") {
				individualPagesScrollContainer.hide();
				overlaidImagePreview.css("display", "inline-flex");
				overlaidImagePreview.css("background-color", ORANGE_COLOUR);

				newPageIndex = OVERLAID_OBJECT_INDEX;
			} else if (previewMode === "Page-by-page") {
				individualPagesScrollContainer.show();
				overlaidImagePreview.hide();

				$("#scroll .scrollPageContainer").css("background-color", "transparent");
				$("#page0").parent().css("background-color", ORANGE_COLOUR);

				newPageIndex = 0;
			}

			switchToNewPage(newPageIndex);
		});
	}

	// populates workbench data with initial values
	function initWorkbenchData() {
		var result = [];

		// init the pages data for scroll mode
		for (var i = 0; i < pageImageData.length; i++)
			result[i] = initPageData(pageImageData[i], null);

		// init data for overlaid mode
		result[OVERLAID_OBJECT_INDEX] = initPageData(overlaidPagesImageData, null)

		return result;
	}

	function initPageData(pageImageData, wbProgress) {
		var naturalAspectRatio = -1;
		var result = {
			image: new Image(),
			width: -1,
			height: startHeight,
			crops: [{
				x: startX,
				y: startY,
				rotation: 0,
				scaleX: 1,
				scaleY: 1,
			}],
		};

		// set page image source & height
		result.image.src = pageImageData;
		result.image.height = startHeight;

		// natural aspect ratio of the image
		naturalAspectRatio = result.image.naturalHeight / result.image.naturalWidth;

		//set width of the object and image according to startHeight and natural
		// aspect ratio
		result.width = result.image.width = result.height
			/ naturalAspectRatio;


		return result;
	}

	function checkForSavedProgress() {
		$.get('/workbench/progress', (wbProgress) => {
			if (wbProgress) {
				updateWorkbenchPageData(currentPageNumber, wbProgress[currentPageNumber]);
				refreshCurrentPage();

				for (var i = 0; i < wbProgress.length; i++)
					updateWorkbenchPageData(i, wbProgress[i]);

				refreshCurrentPage();
			}
		});
	}

	function updateWorkbenchPageData(pageIndex, wbPageProgress) {
		WORKBENCH_DATA[pageIndex].width = wbPageProgress.width;
		WORKBENCH_DATA[pageIndex].height = wbPageProgress.height;
		WORKBENCH_DATA[pageIndex].crops = wbPageProgress.crops;
	}

	function saveWorkbenchProgress() {
		if (workbenchStateChanged) {
			$.ajax({
				url: "/workbench/progress",
				contentType: 'application/json',
				method: 'POST',
				data: JSON.stringify(getWorkbenchDataNoImages()),
				success: () => workbenchStateChanged = false,
			});
		}
	}

	function getWorkbenchDataNoImages() {
		var result = [WORKBENCH_DATA.length];

		for (var i = 0; i < WORKBENCH_DATA.length; i++) {
			// cloning WORKBENCH_DATA
			result[i] = Object.assign({}, WORKBENCH_DATA[i]);
			delete result[i].image;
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
			if (currentCropNumber > 0) {
				goToCrop(currentCropNumber - 1);
				refreshCurrentPage();

				$("#nextCrop").show();
				$("#addCrop").hide();

				if (currentCropNumber == 0) {
					$("#prevCrop").hide();
				}
			}
		});

		$("#nextCrop").click(function() {
			var currentTotalCrops = WORKBENCH_DATA[currentPageNumber].crops.length;
			if (currentCropNumber + 1 < currentTotalCrops) {
				goToCrop(currentCropNumber + 1);
				refreshCurrentPage();

				$("#prevCrop").show();

				if (currentCropNumber + 1 == currentTotalCrops) {
					$("#nextCrop").hide();
					$("#addCrop").show();
				}
			}
		});

		$("#addCrop").click(function() {
			WORKBENCH_DATA[currentPageNumber].crops.push({
				x: startX,
				y: startY,
				rotation: 0,
				scaleX: 1,
				scaleY: 1,
			});
			goToCrop(currentCropNumber + 1);
			refreshCurrentPage();
			$("#prevCrop").show();
		});
	}

	function initTrashButton() {
		$("#btnTrash").click(function() {
			var totalCrops = WORKBENCH_DATA[currentPageNumber].crops.length;

			// if there's more than 1 crop
			if (totalCrops > 1) {
				// remove the current cropped page
				WORKBENCH_DATA[currentPageNumber].crops.splice(currentCropNumber, 1);

				// refresh total crops
				totalCrops = WORKBENCH_DATA[currentPageNumber].crops.length;

				// if we're not on the last crop, stay on the current crop index 
				// (which is the next crop as the current one was just deleted)
				if (currentCropNumber + 1 <= totalCrops)
					goToCrop(currentCropNumber);
				else
					goToCrop(currentCropNumber - 1);	// if we're on the last crop, just go to the previous index						

				// update the UI controls
				if (currentCropNumber > 0) {
					$("#prevCrop").show();

					if (currentCropNumber + 1 >= totalCrops) {
						$("#nextCrop").hide();
						$("#addCrop").show();
					}
				} else {
					$("#prevCrop").hide();

					if (totalCrops <= 1) {
						$("#nextCrop").hide();
						$("#addCrop").show();
					}
				}

				// refresh the book page on the workbench
				refreshCurrentPage();
			}
		});
	}

	function initResetButton() {
		$("#btnReset").click(function() {
			WORKBENCH_DATA[currentPageNumber].crops[currentCropNumber] = {
				x: startX,
				y: startY,
				rotation: 0,
				scaleX: 1,
				scaleY: 1,
			};
			refreshCurrentPage();
		});
	}

	function initSaveButton() {
		$("#btnSave").click(function(event) {
			event.preventDefault();

			var customMatrix = getRelativeMatrix();
			var workbenchMode = $("#previewSelect").val();

			var workbenchData = {
				viewPort: BASE_VIEW_PORT,
				workbenchMode: workbenchMode,
				pages: WORKBENCH_DATA,
				overlaidObjectIndex: OVERLAID_OBJECT_INDEX,
				matrix: getRelativeMatrix(),
				screenSize: {
					width: DEVICE_WIDTH,
					height: DEVICE_HEIGHT,
				}
			};

			var form;
			form = $('<form/>', {
				action: "/download",
				method: "POST",
				style: 'display: none;',
			});

			$('<input />', {
				type: 'hidden',
				name: "workbenchData",
				value: JSON.stringify(workbenchData)
			}).appendTo(form);

			submittingForm = true;
			form.appendTo('body').submit();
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
	function resizePageImageLayer() {
		const pageImageLayer = stage.findOne(pageLayerSelector);
		const anchorLayer = stage.findOne(anchorLayerSelector);

		pageImageLayer.size(anchorLayer.size());
		pageImageLayer.scale(anchorLayer.scale());
		pageImageLayer.position(anchorLayer.position());
	}

	function redoViewport() {
		var viewPortOverlay = constructViewPortOverlay();

		var vpLayer = stage.findOne(viewPortLayerSelector);

		vpLayer.destroyChildren();
		vpLayer.add(viewPortOverlay.overlayArea);
		vpLayer.add(viewPortOverlay.cropRect);

		var bgLayer = stage.findOne(backGroundLayerSelector);

		bgLayer.destroyChildren();
		bgLayer.add(viewPortOverlay.bgWhiteRect);
	}

	function constructViewPortOverlay() {
		const vpColor = '#122D42';
		const vpOpacity = 0.8;

		const vpHeight = (70 / 100) * stage.height();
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

		var outNW = { x: 0 - stageOffset.x - padding, y: 0 - stageOffset.y - padding };
		var outNE = { x: stage.width() + stageOffset.x + padding, y: 0 - stageOffset.y - padding };
		var outSW = { x: 0 - stageOffset.x - padding, y: stage.height() + stageOffset.y + padding };
		var outSE = { x: stage.width() + stageOffset.x + padding, y: stage.height() + stageOffset.y + padding };

		var inNW = { x: vpBorderWidth, y: vpBorderHeight };
		var inSW = { x: vpBorderWidth, y: vpBorderHeight + vpHeight };
		var inSE = { x: vpBorderWidth + vpWidth, y: vpBorderHeight + vpHeight };
		var inNE = { x: vpBorderWidth + vpWidth, y: vpBorderHeight };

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
	function zoom(mode) {
		var scaleBy = 1.15;
		var zoomSteps = 2;

		// check for +/- zoomSteps
		var zoomLimitReached = false;
		if (mode === true)
			zoomLimitReached = ((stage.scaleX() * scaleBy) > Math.pow(scaleBy, zoomSteps));
		else
			zoomLimitReached = ((stage.scaleX() / scaleBy) < Math.pow(scaleBy, -zoomSteps));

		if (!zoomLimitReached) {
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
	function getAspectRatio(width, height) {
		//var aspectRatio = 1;

		//if (device == "kindle") {
		//	aspectRatio = 1.35074626866;
		//}

		var aspectRatio = height / width;

		return aspectRatio;
	}

	function debounce(func, interval) {
		var lastCall = -1;
		return function() {
			clearTimeout(lastCall);
			var args = arguments;
			var self = this;
			lastCall = setTimeout(function() {
				func.apply(self, args);
			}, interval);
		};
	}

	function syncPagePreview() {
		const pageLayer = stage.findOne(pageLayerSelector);
		const visiblePagePreview = pageLayer.findOne(pageSelector);

		visiblePagePreview.position(currentPage.position());
		visiblePagePreview.rotation(currentPage.rotation());
		visiblePagePreview.skew(currentPage.skew());
		visiblePagePreview.scale(currentPage.scale());

		pageLayer.draw();
	}

	// add current page image to layer
	function refreshCurrentPage() {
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
	function loadCurrentPageObject(oldPage) {
		const pageData = WORKBENCH_DATA[currentPageNumber];

		var result = oldPage;

		result.image(pageData.image);

		result.x(pageData.crops[currentCropNumber].x);
		result.y(pageData.crops[currentCropNumber].y);

		result.rotation(pageData.crops[currentCropNumber].rotation);

		result.scaleX(pageData.crops[currentCropNumber].scaleX);
		result.scaleY(pageData.crops[currentCropNumber].scaleY);

		return result;
	}

	function updateCropControls() {
		var currentCropsAmount = WORKBENCH_DATA[currentPageNumber].crops.length;

		$("#prevCrop").hide();

		if (currentCropsAmount == 1) {
			$("#nextCrop").hide();
			$("#addCrop").show();
		} else {
			$("#nextCrop").show();
			$("#addCrop").hide();
		}
	}

	function goToCrop(cropNumber) {
		currentCropNumber = cropNumber;

		var pageNumber = currentPageNumber + 1;
		var totalPages = WORKBENCH_DATA.length - 1;
		var pageIndicatorText = pageNumber + '/' + totalPages;

		// if we have the overlaid pages preview selected
		if (currentPageNumber === OVERLAID_OBJECT_INDEX)
			pageIndicatorText = 'ALL';

		var currentCropsAmount = WORKBENCH_DATA[currentPageNumber].crops.length;
		var cropsIndicatorText = (currentCropNumber + 1) + '/' + currentCropsAmount

		$('#currPage').text(pageIndicatorText);
		$('#currCrop').text(cropsIndicatorText);
	}

	function getViewPort() {
		var dottedCropRect = stage.findOne(viewPortLayerSelector).findOne(dottedCropRectSelector);

		return {
			x: dottedCropRect.x(),
			y: dottedCropRect.y(),
			width: dottedCropRect.width(),
			height: dottedCropRect.height(),
		};
	}

	// ----------------------------------------- UTILS ------------------------------------------------------------------

	function getUrlVars() {
		var vars = [], hash;
		var hashes = window.location.href.slice(window.location.href.indexOf('?') + 1).split('&');
		for (var i = 0; i < hashes.length; i++) {
			hash = hashes[i].split('=');
			vars.push(hash[0]);
			vars[hash[0]] = hash[1];
		}
		return vars;
	}
});