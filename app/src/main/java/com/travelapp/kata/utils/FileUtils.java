package com.travelapp.kata.utils;

import android.content.Context;
import android.os.Environment;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.UnsupportedEncodingException;
import java.io.Writer;
import java.text.SimpleDateFormat;
import java.util.Date;

public class FileUtils
{
	public static String NAME_EIMS = "/eims/";
	public static String NAME_EIMS_CAMERA = "/eims/camera";
	private String STRSAVEPATH;
	private String BlueToothName;
	private String theFileName;
	private String thepath;
	private File tmpFile;
	private File tmpFile_Camera;

	private static Context mContext;
	
	public static FileUtils instance;
	private String FileandCamera;
	
	public static FileUtils getInstance(Context context)
	{
		if(instance == null)
		{
			instance = new FileUtils(context);
		}
		return instance;
	}
	public FileUtils(Context context)
	{
		mContext = context;	
		
	}
	
	public void FileExeute(String type)
	{
		if( type.equals(NAME_EIMS))
		{
			FileandCamera = NAME_EIMS;
		}
		else if( type.equals(NAME_EIMS_CAMERA))
		{
			FileandCamera = NAME_EIMS_CAMERA;
		}
		BlueToothName = SharepreferenceUtils.getInstance(mContext).getPreferences().replace("SP2100-","");//SharedData.mHandyNo;
		if(BlueToothName == "" || BlueToothName == null)
		{
			Toast.makeText(mContext, "기기번호가 없습니다. \n 기기를 등록해주세요.", Toast.LENGTH_SHORT).show();;
		}
		else
		{
			BlueToothName += "/";
			STRSAVEPATH = Environment.getExternalStorageDirectory()+type;
			STRSAVEPATH += BlueToothName;
			theFileName = FileName();
			thepath = STRSAVEPATH+theFileName+".txt";
			File lfile = null;
			
			if( !isDirectory(STRSAVEPATH))
			{
				makeDirectory(STRSAVEPATH);			
			}	

			if( FileandCamera.equals(NAME_EIMS))
			{				
				if(!isFile(thepath))
				{
					tmpFile = makeFile(thepath);
				}
				else
				{
					if( tmpFile == null)
					{
						tmpFile = new File(thepath);
						
					}								
				}
			}
			else if ( FileandCamera.equals(NAME_EIMS_CAMERA))
			{				
				if(!isFile(thepath))
				{
					tmpFile_Camera = makeFile(thepath);
				}
				else
				{
					if( tmpFile_Camera == null)
					{
						tmpFile_Camera = new File(thepath);
					}								
				}
			}		
		}	
	}
	
	public File getFile()
	{
		File rFile = null;
		if( FileandCamera.equals(NAME_EIMS))
		{
			rFile = tmpFile;
		}
		else if ( FileandCamera.equals(NAME_EIMS_CAMERA) )
		{
			rFile = tmpFile_Camera;
		}
		return rFile;
	}
	
	private File makeDirectory(String dir_path)
	{
		File dir = new File(dir_path);
        if (!dir.exists())
        {
            dir.mkdirs();
        } 
        return dir;
    }
	
	private String FileName()
	{
		long now = System.currentTimeMillis();
		Date date = new Date(now);
		
		SimpleDateFormat CurDateFormat = new SimpleDateFormat("yyyy-MM-dd");
		String strCurDate = CurDateFormat.format(date);
		
		return strCurDate;
	}
	
	private File makeFile(String file_path)
	{
		boolean isSuccess = false;
		File file = null;
		if(file_path != null)
		{
			file = new File(file_path);
            if(file!=null&&!file.exists())
            {
                try 
                {
                    isSuccess = file.createNewFile();
                }
                catch (IOException e) {
                    e.printStackTrace();
                } 
                finally
                {
                	if(isSuccess)
                	{
                		
                	}
                }
            }
            else
            {
                //Log.i( TAG , "file.exists" );
            }
		}      
        
        return file;
    }
	private String getAbsolutePath(File file)
	{
        return ""+file.getAbsolutePath();
    }

	private boolean isFile(String path)
	{		
		File file = null;
		boolean result;
		if( path != null)
		{
			file = new File(path);
		}
		else
		{
			result=false;
		}		
        
        if(file!=null&&file.exists()&&file.isFile())
        {
            result=true;
        }else{
            result=false;
        }
        return result;
    }
	
	public boolean isFileCheck()
	{
		return isFile(thepath);
	}
	
	private boolean isDirectory(String dir)
	{
        boolean result;
        File file = new File(dir);
        if(dir!=null&&file.isDirectory())
        {
            result=true;
        }
        else
        {
            result=false;
        }
        return result;
    }	
	
	public boolean writeFile(File file , String file_content) throws UnsupportedEncodingException
	{
        boolean result;
        FileOutputStream fos;
        Writer out;
        if(file!=null&&file.exists()&&file_content!=null)
        {
            try
            {
                fos = new FileOutputStream(file);
                out = new OutputStreamWriter(fos, "UTF-8");
                try
                {
                	out.write(file_content);
                	out.close();
                } 
                catch (IOException e)
                {
                    e.printStackTrace();
                }
            } catch (FileNotFoundException e)
            {
                e.printStackTrace();
            }
            result = true;
        }
        else
        {
            result = false;
        }
        return result;
    }
	
	public boolean writeFileAdd(File file , String file_content) throws UnsupportedEncodingException
	{
		String theReadFileString = readFile();
		
		boolean result;
        FileOutputStream fos;
        Writer out;
        if(file!=null&&file.exists()&&file_content!=null)
        {
            try
            {
                fos = new FileOutputStream(file);
                out = new OutputStreamWriter(fos, "UTF-8");
                try
                {
                	out.write(theReadFileString+file_content);
                	out.close();
                } 
                catch (IOException e)
                {
                    e.printStackTrace();
                }
            } catch (FileNotFoundException e)
            {
                e.printStackTrace();
            }
            result = true;
        }
        else
        {
            result = false;
        }
        return result;
    }
	
	public String readFile()
	{
		String theReturn = null ;
		File file = getFile();
		int readcount=0;
		
        if(file!=null&&file.exists())
        {
            try {
                FileInputStream fis = new FileInputStream(file);
                readcount = (int)file.length();
                byte[] buffer = new byte[readcount];
                
                fis.read(buffer);                
                theReturn= new String(buffer);
                fis.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return theReturn;

    }

	
}
