use crate::errors::CalcError;
use crate::evaluator::evaluate_expression;
use crate::formatter::format_number;
use crate::memory::GLOBAL_MEMORY;
use crate::scientific::AngleMode;
use crate::unit_converter::{convert_unit, get_unit_catalog};
use jni::objects::{JClass, JString};
use jni::sys::{jdouble, jint, jstring};
use jni::JNIEnv;
use serde::Serialize;
use std::panic;

#[derive(Serialize)]
#[serde(rename_all = "camelCase")]
struct BridgeResponse<T: Serialize> {
    ok: bool,
    data: Option<T>,
    error_code: Option<&'static str>,
    error: Option<String>,
}

fn ok_json<T: Serialize>(data: T) -> String {
    let resp = BridgeResponse {
        ok: true,
        data: Some(data),
        error_code: None,
        error: None,
    };
    serde_json::to_string(&resp).unwrap_or_else(|_| {
        r#"{"ok":false,"data":null,"errorCode":"SERIALIZATION_ERROR","error":"Failed to serialize response"}"#.to_string()
    })
}

fn err_json(err: CalcError) -> String {
    let resp = BridgeResponse::<()> {
        ok: false,
        data: None,
        error_code: Some(err.error_code()),
        error: Some(err.user_message()),
    };
    serde_json::to_string(&resp).unwrap_or_else(|_| {
        r#"{"ok":false,"data":null,"errorCode":"INTERNAL_ERROR","error":"Unknown error"}"#.to_string()
    })
}

fn to_jstring(env: &mut JNIEnv, value: String) -> jstring {
    env.new_string(value)
        .map(|s| s.into_raw())
        .unwrap_or(std::ptr::null_mut())
}

fn get_string(env: &mut JNIEnv, s: &JString) -> Result<String, CalcError> {
    env.get_string(s)
        .map(|js| js.into())
        .map_err(|_| CalcError::SyntaxError("Invalid UTF-8 string passed across JNI".to_string()))
}

fn clamp_precision(p: jint) -> u8 {
    p.clamp(1, 15) as u8
}

#[no_mangle]
pub extern "system" fn Java_com_example_core_RustBridge_nativeEvaluate(
    mut env: JNIEnv,
    _class: JClass,
    expression: JString,
    angle_mode: JString,
    ans: jdouble,
    precision: jint,
) -> jstring {
    let json = panic::catch_unwind(panic::AssertUnwindSafe(|| {
        let expr_str = match get_string(&mut env, &expression) {
            Ok(s) => s,
            Err(e) => return err_json(e),
        };
        let mode_str = get_string(&mut env, &angle_mode).unwrap_or_else(|_| "DEG".to_string());
        let mode = AngleMode::from_str_lossy(&mode_str);
        match evaluate_expression(&expr_str, mode, ans, clamp_precision(precision)) {
            Ok(res) => ok_json(res),
            Err(e) => err_json(e),
        }
    }))
    .unwrap_or_else(|_| {
        r#"{"ok":false,"data":null,"errorCode":"INTERNAL_PANIC","error":"Calculation engine error"}"#.to_string()
    });
    to_jstring(&mut env, json)
}

#[no_mangle]
pub extern "system" fn Java_com_example_core_RustBridge_nativeMemoryOp(
    mut env: JNIEnv,
    _class: JClass,
    op: JString,
    operand: jdouble,
    precision: jint,
) -> jstring {
    let json = panic::catch_unwind(panic::AssertUnwindSafe(|| {
        let op_str = match get_string(&mut env, &op) {
            Ok(s) => s,
            Err(e) => return err_json(e),
        };
        match GLOBAL_MEMORY.execute(&op_str, operand, clamp_precision(precision)) {
            Ok(snap) => ok_json(snap),
            Err(e) => err_json(e),
        }
    }))
    .unwrap_or_else(|_| {
        r#"{"ok":false,"data":null,"errorCode":"INTERNAL_PANIC","error":"Memory engine error"}"#.to_string()
    });
    to_jstring(&mut env, json)
}

#[no_mangle]
pub extern "system" fn Java_com_example_core_RustBridge_nativeConvertUnit(
    mut env: JNIEnv,
    _class: JClass,
    category: JString,
    from_unit: JString,
    to_unit: JString,
    value: jdouble,
    precision: jint,
) -> jstring {
    let json = panic::catch_unwind(panic::AssertUnwindSafe(|| {
        let cat = match get_string(&mut env, &category) {
            Ok(s) => s,
            Err(e) => return err_json(e),
        };
        let from = match get_string(&mut env, &from_unit) {
            Ok(s) => s,
            Err(e) => return err_json(e),
        };
        let to = match get_string(&mut env, &to_unit) {
            Ok(s) => s,
            Err(e) => return err_json(e),
        };
        match convert_unit(&cat, &from, &to, value, clamp_precision(precision)) {
            Ok(res) => ok_json(res),
            Err(e) => err_json(e),
        }
    }))
    .unwrap_or_else(|_| {
        r#"{"ok":false,"data":null,"errorCode":"INTERNAL_PANIC","error":"Unit conversion error"}"#.to_string()
    });
    to_jstring(&mut env, json)
}

#[no_mangle]
pub extern "system" fn Java_com_example_core_RustBridge_nativeGetUnitCatalog(
    mut env: JNIEnv,
    _class: JClass,
) -> jstring {
    let json = panic::catch_unwind(|| ok_json(get_unit_catalog())).unwrap_or_else(|_| {
        r#"{"ok":false,"data":null,"errorCode":"INTERNAL_PANIC","error":"Catalog error"}"#.to_string()
    });
    to_jstring(&mut env, json)
}

#[no_mangle]
pub extern "system" fn Java_com_example_core_RustBridge_nativeFormatNumber(
    mut env: JNIEnv,
    _class: JClass,
    value: jdouble,
    precision: jint,
) -> jstring {
    let json = panic::catch_unwind(|| match format_number(value, clamp_precision(precision)) {
        Ok(formatted) => ok_json(formatted),
        Err(e) => err_json(e),
    })
    .unwrap_or_else(|_| {
        r#"{"ok":false,"data":null,"errorCode":"INTERNAL_PANIC","error":"Formatting error"}"#.to_string()
    });
    to_jstring(&mut env, json)
}
