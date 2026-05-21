package com.dileep.util;

import java.io.InputStream;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

public class KeyLoaderUtil {

//	public static PublicKey loadPublicKey(String path) throws Exception {
//		String key = Files.readString(Path.of(path));
//		byte[] decoded = Base64.getDecoder().decode(key);
//		X509EncodedKeySpec spec = new X509EncodedKeySpec(decoded);
//		return KeyFactory.getInstance("RSA").generatePublic(spec);
//	}

	public static PublicKey loadPublicKey(String path) throws Exception {
		InputStream inputStream = KeyLoaderUtil.class.getClassLoader().getResourceAsStream(path);
		if (inputStream == null) {
			throw new RuntimeException("Public key not found : " + path);
		}
		String key = new String(inputStream.readAllBytes());
		byte[] decoded = Base64.getDecoder().decode(key);
		X509EncodedKeySpec spec = new X509EncodedKeySpec(decoded);
		return KeyFactory.getInstance("RSA").generatePublic(spec);
	}

}


