package com.logilite.esignature.topaz.webui.component;

import org.adempiere.webui.component.Button;
import org.adempiere.webui.component.Panel;
import org.adempiere.webui.event.DialogEvents;
import org.adempiere.webui.theme.ThemeManager;
import org.adempiere.webui.util.ZKUpdateUtil;
import org.compiere.model.MImage;
import org.compiere.util.Env;
import org.zkoss.image.AImage;
import org.zkoss.zk.ui.event.Event;
import org.zkoss.zk.ui.event.EventListener;
import org.zkoss.zk.ui.event.Events;
import org.zkoss.zul.Div;
import org.zkoss.zul.Image;

import com.logilite.esignature.topaz.webui.window.WSignatureDialog;

public class SignatureImgBox extends Panel implements EventListener <Event>
{
	/**
	 * 
	 */
	private static final long	serialVersionUID	= -402997702348672867L;

	private MImage				mImage				= null;

	private Image				image				= null;
	
	private Button				btnAU				= null;
	
	private Button				btnClear			= null;

	private boolean				isReadWrite			= true;

	private boolean				isCreateImageRecord	= true;

	/**
	 * @param isCreateImageRecord
	 *            If true then create entry of signature in AD_Image table.
	 */
	public SignatureImgBox(boolean isCreateImageRecord)
	{
		this.isCreateImageRecord = isCreateImageRecord;
		image = new Image();
		Div imgContainer = new Div();
		imgContainer.setWidth("100%");
		imgContainer.setHeight("80%");
		imgContainer.setStyle("border: 1px solid;");
		imgContainer.appendChild(image);
		
		
		btnAU = new Button();
		btnAU.setId("AddUpdate");
		btnClear = new Button();
		btnClear.setId("Delete");
		btnClear.setTooltiptext("Remove");
		String addimageUrl;
		String clearimageUrl;
		if (ThemeManager.isUseFontIconForImage())
		{
			btnAU.setTooltiptext("New");
			addimageUrl = "z-icon-New";
			clearimageUrl = "z-icon-Delete";
			btnAU.setIconSclass(addimageUrl);
			btnClear.setIconSclass(clearimageUrl);
		}
		else
		{
			btnAU.setTooltiptext("New");
			addimageUrl = ThemeManager.getThemeResource("images/New16.png");
			clearimageUrl = ThemeManager.getThemeResource("images/Delete16.png");
			btnAU.setImage(addimageUrl);
			btnClear.setImage(clearimageUrl);
		}
		btnAU.addEventListener(Events.ON_CLICK, this);
		btnClear.addEventListener(Events.ON_CLICK, this);
		appendChild(imgContainer);
		appendChild(btnAU);
		appendChild(btnClear);
		initComponents();
		//this.addEventListener(Events.ON_CLICK, this);
	}

	private void initComponents( )
	{
		this.setSclass("signature-box");
		ZKUpdateUtil.setWindowHeightX(this, 150);
		ZKUpdateUtil.setWindowWidthX(this, 150);
		image.setWidth("100%");
		image.setHeight("100%");
	}

	private void setEnabledCursor(boolean enable)
	{
		if (enable) {
			this.setStyle("cursor: pointer;");
			btnAU.setStyle("cursor: pointer;");
			btnClear.setStyle("cursor: pointer;");
			btnAU.setEnabled(true);
			btnClear.setEnabled(true);
		}
		else {
			this.setStyle("cursor: default;");
			btnAU.setStyle("cursor: default;");
			btnClear.setStyle("cursor: default;");
			btnAU.setEnabled(false);
			btnClear.setEnabled(false);
		}
	}

	public void setReadWrite(boolean isReadWrite)
	{
		this.isReadWrite = isReadWrite;
		setEnabledCursor(isReadWrite);
	}

	public boolean isReadWrite( )
	{
		return isReadWrite;
	}

	@Override
	public boolean addEventListener(String evtnm, EventListener <?> listener)
	{
		return image.addEventListener(evtnm, listener);
	}

	/**
	 * @param aImage set content to image
	 */
	public void setContent(AImage aImage)
	{
		image.setContent(aImage);
		if (aImage != null)
			applyEditButton();
		else
			applyNewButton();
	}

	private void applyNewButton()
	{
		String addimageUrl;
		if (ThemeManager.isUseFontIconForImage())
		{
			btnAU.setTooltiptext("New");
			addimageUrl = "z-icon-New";
		}
		else
		{
			btnAU.setTooltiptext("Edit");
			addimageUrl = ThemeManager.getThemeResource("images/New16.png");
		}
		btnAU.setIconSclass(addimageUrl);
		removeChild(btnClear);
	}

	private void applyEditButton()
	{
		String addimageUrl;
		if (ThemeManager.isUseFontIconForImage())
		{
			btnAU.setTooltiptext("Edit");
			addimageUrl = "z-icon-Edit";
		}
		else
		{
			btnAU.setTooltiptext("Edit");
			addimageUrl = ThemeManager.getThemeResource("images/EditRecord16.png");
		}
		btnAU.setIconSclass(addimageUrl);
		appendChild(btnClear);
		
	}

	public AImage getAImage( )
	{
		return (AImage) image.getContent();
	}

	public Image getImage( )
	{
		return image;
	}

	public MImage getMImage( )
	{
		return mImage;
	}

	public int getAD_Image_ID( )
	{
		if (isCreateImageRecord && mImage != null)
			return mImage.getAD_Image_ID();
		return 0;
	}

	public void setMImage(MImage mImage)
	{
		this.mImage = mImage;
	}

	@Override
	public void onEvent(Event event) throws Exception
	{

		if (Events.ON_CLICK.equals(event.getName()) && event.getTarget().getId().equalsIgnoreCase("AddUpdate") && isReadWrite())
		{
			final WSignatureDialog sign;
			if (isCreateImageRecord)
				sign = new WSignatureDialog(mImage);
			else
				sign = new WSignatureDialog(getAImage());
			sign.addEventListener(DialogEvents.ON_WINDOW_CLOSE, new EventListener <Event>() {

				@Override
				public void onEvent(Event event) throws Exception
				{
					if (!sign.isCancel())
					{
						if (isCreateImageRecord)
						{
							int AD_Image_ID = sign.getAD_Image_ID();
							if (AD_Image_ID != 0)
							{
								mImage = MImage.get(Env.getCtx(), Integer.valueOf(AD_Image_ID));
							}
						}
						else
						{
							setContent(sign.getAImage());
						}
						Events.sendEvent(Events.ON_CHANGE, image, null);
					}
				}
			});
		}else if(Events.ON_CLICK.equals(event.getName()) && event.getTarget().getId().equalsIgnoreCase("Delete") && isReadWrite()) {
			AImage img = null;
			image.setContent(img);
			mImage = null;
			Events.sendEvent(Events.ON_CHANGE, image, null);
		}
	}
}
