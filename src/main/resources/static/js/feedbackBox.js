$(function() {
	//window.addEventListener('resize', positionFeedbackBox, true);
	
	var feedbackBox = $('#feedbackBox');
	var feedbackHeader = $('#feedbackBox #feedbackHeader');		
	var feedbackBody = $('#feedbackBox #feedbackBody');
	
	
	feedbackHeader.click(function() {
		if(parseInt(feedbackBox.css('bottom')) < 0){
			feedbackBox.animate({bottom: '0px'},'fast', null);
		}else{
			feedbackBox.animate({bottom: - feedbackBody.outerHeight()},'fast', null);
		}	
	});
	
/*	function positionFeedbackBox() {
		//var bottom = (feedbackBox.outerHeight() - feedbackHeader.outerHeight()) * -1;
		var bottom = feedbackBody.outerHeight() * -1; 
	
		console.log(feedbackBox.outerHeight());
		console.log(feedbackHeader.outerHeight());
		console.log(bottom);
		
		feedbackBox.css('bottom', bottom);
	}*/
});