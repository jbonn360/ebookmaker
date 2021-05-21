$(function() {
	window.addEventListener('resize', debounce(rePositionFbBoxBottom, 20), true);
	
	var screenWidth = $(window).width();
	var mobileWidthThreshold = 425;
	
	var body = $('body');
	var mainContainer = $('#mainContainer');
	var workbenchControls = $('.wbControl');
	
	var feedbackButtonVertical = $('#feedbackButtonVertical');
	var feedbackBox = $('#feedbackBox');
	var feedbackHeader = $('#feedbackBox #feedbackHeader');	
	var feedbackHeaderText = $('#feedbackBox #feedbackHeader #headerText');	
	var feedbackBody = $('#feedbackBox #feedbackBody');
	
	var txtEmail = feedbackBody.find('#txtFbEmail');
	var txtMessage = feedbackBody.find('#txtFbMessage');
	
	var closedBottomHeight = (-feedbackBody.outerHeight());
	
	var shown = false;
	var clickedOnFeedbackBody = false;
	
	var isWorkbench = isWorkbench();
	
	// For feedback form to not be scroll-through on mobile devices 
	feedbackBody.on('touchmove', function(e){
		e.preventDefault();
	});
	
	body.on('touchend', function(e){	
		if(shown){
			if($(feedbackBox).has(e.target).length < 1)	{
				setTimeout(() =>{ 
					hideFeedbackBox();							
				}, 150);					
			}								
		}			
	});
	
	// Used in workbench to save space 
	feedbackButtonVertical.click(() => {
		if(!shown)
			showFeedbackBox();
	});
	
	feedbackHeader.click(function() {
		if(!shown)				
			showFeedbackBox();
		else
			hideFeedbackBox();			
	});
	
	feedbackBody.click((e) => {
		if($(e.target).is("input") || $(e.target).is("textarea"))
			clickedOnFeedbackBody = false;
		else
			clickedOnFeedbackBody = true;
	});
	
	$('#btnFbSubmit').click(function() {
		var email = $('#txtFbEmail').val();
		var message = $('#txtFbMessage').val();
		
		$.post('/feedback', {email: email, message: message}, function(data){
			if(data == true){
				console.log('Thanks for your feedback!');
			}			
		}, 'json');
	});
	
	function isWorkbench(){
		var bodyId = body.attr('id');
	
		if(bodyId)
			if(bodyId == 'workbench')
				return true;
		
		return false;
	}
	
	function showFeedbackBox(){
		screenWidth = $(window).width();		
		feedbackBox.addClass('shown');	
		
		if(isWorkbench) {
			feedbackBox.show();
			feedbackButtonVertical.hide();
		}			
		
		if(screenWidth <= mobileWidthThreshold){
			mainContainer.css('filter', 'blur(10px)');
			mainContainer.css('pointer-events', 'none');	
			setWorkbenchControlsPointerEvents('none');
		}else
			feedbackBox.animate({bottom: '0'},'fast', null);
		
		shown = true;
	}
	
	function hideFeedbackBox(){		
		screenWidth = $(window).width();		
		closedBottomHeight = (-feedbackBody.outerHeight());		
		feedbackBox.removeClass('shown');
		
		feedbackBox.removeAttr('style');		
		mainContainer.removeAttr('style');	
		setWorkbenchControlsPointerEvents('auto');	
		
		if(screenWidth <= mobileWidthThreshold)	{						
		}	
		else{									
			// Reset bottom to '0' before bringing it downward in case this
			// is a direct resize from mobile mode to desktop mode 
			feedbackBox.css('bottom', 0);			
			feedbackBox.animate({bottom: closedBottomHeight},'fast', null);
		}		
		
		if(isWorkbench) {
			feedbackBox.hide();
			feedbackButtonVertical.show();
		}			
		
		shown = false;
	}
	
	// Need to handle button pointer events separately from mainContainer
	function setWorkbenchControlsPointerEvents(mode){
		if(isWorkbench){
			for(var i = 0; i < workbenchControls.length; i++){
				$(workbenchControls[i]).css('pointer-events', mode);
			}	
		}				
	}
	
	function rePositionFbBoxBottom() {
		screenWidth = $(window).width();	
		
		if(shown){			
			if(!txtEmail.is(":focus") && !txtMessage.is(":focus"))
				if(clickedOnFeedbackBody)
					clickedOnFeedbackBody = false;
				else{
					hideFeedbackBox();		
				}									
		}
				
		if(!txtEmail.is(":focus") && !txtMessage.is(":focus") && 
			(screenWidth > mobileWidthThreshold))	{
			closedBottomHeight = (-feedbackBody.outerHeight());	
			feedbackBox.css('bottom', closedBottomHeight);	
		}	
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
});