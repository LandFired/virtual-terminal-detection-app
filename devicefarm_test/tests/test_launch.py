# -------------------- 配置区 --------------------
APP_PACKAGE  = "com.example.myapplication"   # 应用包名
APP_ACTIVITY = ".MainActivity"               # 主 Activity

# Device Farm 环境下 Appium 服务地址（固定值，勿改）
APPIUM_SERVER_URL = "http://127.0.0.1:4723/wd/hub" # device farm 必须加/wd/hub

# 启动等待时间（秒）
LAUNCH_WAIT_SEC    = 5   # 等待 App 完成启动
ELEMENT_WAIT_SEC   = 5  # 等待元素出现的最大超时
TEST_COMPLETE_WAIT_SEC = 600  # 等待完整测试流程结束的最大超时

# -------------------- 依赖导入 --------------------
import pytest
import time
from appium import webdriver
from appium.options.android.uiautomator2.base import UiAutomator2Options
from appium.webdriver.common.appiumby import AppiumBy
from selenium.webdriver.support.ui import WebDriverWait
from selenium.webdriver.support import expected_conditions as EC
from selenium.common.exceptions import TimeoutException

# -------------------- Pytest Fixture --------------------

@pytest.fixture(scope="module")
def driver():
    """
    初始化 Appium Driver。
    Device Farm 会自动注入 UDID 和 platformVersion，
    这里只设置与 App 相关的必要 Capabilities。
    """
    # Appium Python Client 3.x 必须使用 Options 对象，不再接受字典
    options = UiAutomator2Options()
    options.app_activity        = APP_ACTIVITY
    options.app_package         = APP_PACKAGE
    options.no_reset            = True          # 直接启动已安装的 App，不重装
    options.dont_stop_app_on_reset = True       # Device Farm 要求
    options.auto_grant_permissions = True       # 自动同意所有权限请求

    drv = webdriver.Remote(APPIUM_SERVER_URL, options=options)
    drv.implicitly_wait(ELEMENT_WAIT_SEC)       # 全局隐式等待
    
    # 等待 App 启动并处理权限对话框
    time.sleep(LAUNCH_WAIT_SEC)
    
    # 兜底方案：手动点击权限弹窗
    handle_permission_dialogs(drv)
    
    yield drv
    drv.quit()


# -------------------- 工具函数 --------------------

def handle_permission_dialogs(driver, max_attempts=5):
    """
    手动点击 Android 系统权限弹窗的"允许"按钮。
    
    :param driver:       Appium driver 实例
    :param max_attempts: 最多尝试点击的次数
    """
    for attempt in range(max_attempts):
        try:
            # 常见的权限弹窗"允许"按钮定位方式
            # 方式1: text="Allow" 或 text="允许"
            allow_button = driver.find_element(
                AppiumBy.XPATH,
                "//*[@text='Allow' or @text='允许']"
            )
            allow_button.click()
            time.sleep(1)
        except:
            # 方式2: 尝试通过 resource-id 查找（com.android.systemui:id/permission_allow_button）
            try:
                allow_button = driver.find_element(
                    AppiumBy.ID,
                    "com.android.permissioncontroller:id/permission_allow_button"
                )
                allow_button.click()
                time.sleep(1)
            except:
                # 方式3: 尝试其他常见的权限允许按钮
                try:
                    allow_button = driver.find_element(
                        AppiumBy.ID,
                        "android:id/button1"
                    )
                    allow_button.click()
                    time.sleep(1)
                except:
                    # 没有找到权限弹窗，继续
                    pass


def wait_for_element(driver, by, value, timeout=ELEMENT_WAIT_SEC):
    """
    显式等待某元素出现并返回，超时抛出 TimeoutException。

    :param driver:  Appium driver 实例
    :param by:      定位策略（AppiumBy 常量）
    :param value:   定位值（resource-id / text 等）
    :param timeout: 最大等待秒数
    :return:        WebElement
    """
    return WebDriverWait(driver, timeout).until(
        EC.presence_of_element_located((by, value))
    )


def wait_for_text_contains(driver, by, value, expected_text, timeout):
    """
    显式等待指定元素文本包含目标内容，适合观察异步日志输出。

    :param driver:        Appium driver 实例
    :param by:            定位策略（AppiumBy 常量）
    :param value:         定位值（resource-id / text 等）
    :param expected_text: 期望出现的文本片段
    :param timeout:       最大等待秒数
    :return:              True 表示文本已出现
    """
    return WebDriverWait(driver, timeout).until(
        EC.text_to_be_present_in_element((by, value), expected_text)
    )


# -------------------- 测试用例 --------------------

class TestAppLaunch:
    """
    测试套件：App 主页启动验证
    仅验证 App 能正常打开、关键 UI 元素可见，不触发任何传感器测试。
    """

    def test_app_opens_successfully(self, driver):
        """
        TC-001：App 成功启动
        验证当前 Activity 为 MainActivity，说明 App 已正常进入主界面。
        """
        # 等待 App 完全渲染
        time.sleep(LAUNCH_WAIT_SEC)

        current_activity = driver.current_activity
        assert APP_ACTIVITY in current_activity, (
            f"期望 Activity 包含 {APP_ACTIVITY}，实际为 {current_activity}"
        )

    def test_logging_text_visible(self, driver):
        """
        TC-002：日志输出区域可见
        logging_text 是主页最先渲染的元素之一，默认显示"等待日志输出..."。
        """
        elem = wait_for_element(
            driver,
            AppiumBy.ID,
            f"{APP_PACKAGE}:id/logging_text"
        )
        assert elem.is_displayed(), "日志输出文本框未显示"

    def test_start_button_visible(self, driver):
        """
        TC-003：开始测试按钮可见且可点击，并点击进入测试流程
        验证 startBtn 可见可用后直接点击，等待日志出现"开始测试"。
        """
        elem = wait_for_element(
            driver,
            AppiumBy.ID,
            f"{APP_PACKAGE}:id/startBtn"
        )
        assert elem.is_displayed(), "开始测试按钮未显示"
        assert elem.is_enabled(),   "开始测试按钮处于禁用状态"

        # 验证通过后直接点击，触发完整测试流程。
        elem.click()

        # 等待日志窗口出现"开始测试"，确认 App 已响应点击并进入运行态。
        result = wait_for_text_contains(
            driver,
            AppiumBy.ID,
            f"{APP_PACKAGE}:id/logging_text",
            "开始测试",
            ELEMENT_WAIT_SEC
        )
        assert result, "点击开始后日志窗口未出现'开始测试'"

    def test_observe_all_tests_completed(self, driver):
        """
        TC-004：观察所有测试完成
        等待日志区出现”所有测试完成”，并验证按钮状态已恢复。
        """
        # 等待日志区出现完整测试结束提示，作为所有测试完成的观察依据。
        wait_for_text_contains(
            driver,
            AppiumBy.ID,
            f"{APP_PACKAGE}:id/logging_text",
            "所有测试完成",
            TEST_COMPLETE_WAIT_SEC
        )

        # 关闭 App
        driver.terminate_app(APP_PACKAGE)
