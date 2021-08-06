var pagesContainer = $('#pagesImages');
checkForCachedImageData();

for(var i = 0; i < pageImageData.length; i++){
	var scrollPageContainer = $('<div >', { class: 'scrollPageContainer'});
	
	var img = $('<img />', { 
	  id: 'page' + i,
	  src: pageImageData[i],
	});
	
	img.appendTo(scrollPageContainer);
	scrollPageContainer.appendTo(pagesContainer);
}

function checkForCachedImageData(){
	if(sessionStorage.getItem('pageImageData') != null)
		pageImageData = JSON.parse(sessionStorage.getItem('pageImageData'));
	
	if(sessionStorage.getItem('overlaidPagesImageData') != null)
		pageImageData = JSON.parse(sessionStorage.getItem('overlaidPagesImageData'));		
}