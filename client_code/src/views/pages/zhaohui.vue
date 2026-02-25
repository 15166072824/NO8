<template>
	<div>
		<div class="forget_view">
			<div class="outTitle_view">
				<div class="outTilte">账号找回</div>
			</div>
			<el-form :model="zhaohuiForm" class="forget_box">
				<div class="list_item">
					<div class="item_label">手机号</div>
					<el-input v-model="zhaohuiForm.shouji" class="list_inp" placeholder="请输入绑定的手机号"></el-input>
				</div>
				<div class="list_item">
					<div class="item_label">验证码</div>
					<el-input v-model="zhaohuiForm.code" class="list_inp" placeholder="请输入验证码" style="width: calc(60% - 120px);">
					</el-input>
					<el-button type="primary" @click="sendCode" :disabled="codeBtnDisabled" style="margin-left: 10px;">{{codeBtnText}}</el-button>
				</div>
				<div class="list_btn">
					<el-button type="primary" @click="zhaohui" class="update_btn">确认找回</el-button>
					<div class="r-login" @click="close">返回登录</div>
				</div>
			</el-form>
		</div>
	</div>
</template>
<script setup>
	import {
		ref,
		getCurrentInstance,
		onMounted,
	} from 'vue';
	const context = getCurrentInstance()?.appContext.config.globalProperties;
	onMounted(()=>{
	})
	const zhaohuiForm = ref({
		shouji: '',
		code: ''
	})
	const codeBtnDisabled = ref(false)
	const codeBtnText = ref('获取验证码')
	const codeTimer = ref(null)
	
	const sendCode = () => {
		if (!zhaohuiForm.value.shouji) {
			context?.$toolUtil.message('请输入手机号', 'error')
			return
		}
		const mobileReg = /^1[3-9]\d{9}$/
		if (!mobileReg.test(zhaohuiForm.value.shouji)) {
			context?.$toolUtil.message('请输入正确的手机号', 'error')
			return
		}
		context.$http.post('yonghu/sendCode', { shouji: zhaohuiForm.value.shouji }).then(res => {
			if (res.data && res.data.code == 0) {
				context?.$toolUtil.message('验证码已发送，请查看控制台（演示环境）', 'success')
				let count = 60
				codeBtnDisabled.value = true
				codeBtnText.value = count + '秒后重试'
				codeTimer.value = setInterval(() => {
					count--
					if (count > 0) {
						codeBtnText.value = count + '秒后重试'
					} else {
						clearInterval(codeTimer.value)
						codeBtnDisabled.value = false
						codeBtnText.value = '获取验证码'
					}
				}, 1000)
			} else {
				context?.$toolUtil.message(res.data.msg || '发送失败', 'error')
			}
		})
	}
	
	const zhaohui = () => {
		if (!zhaohuiForm.value.shouji) {
			context?.$toolUtil.message('请输入手机号', 'error')
			return
		}
		if (!zhaohuiForm.value.code) {
			context?.$toolUtil.message('请输入验证码', 'error')
			return
		}
		context.$http.post('yonghu/zhaohui', zhaohuiForm.value).then(res => {
			if (res.data && res.data.code == 0) {
				context?.$toolUtil.message('账号找回成功，请重新登录', 'success')
				setTimeout(() => {
					close()
				}, 1500)
			} else {
				context?.$toolUtil.message(res.data.msg || '找回失败', 'error')
			}
		})
	}
	
	const close = () => {
		context?.$router.push({
			path: "/login"
		});
	}
</script>

<style lang="scss" scoped>
	.forget_view {
        background-image: url("http://clfile.zggen.cn/20250118/2e4ceeeee8254e16adf5ec27bff6ed95.jpg")!important;
		.outTitle_view {
			.outTilte {
			}
		}
		.forget_box {
			.list_item {
				.item_label {
				}
				:deep(.list_inp) {
				}
				:deep(.list_sel) {
					.select-trigger{
						height: 100%;
						.el-input{
							height: 100%;
						}
					}
				}
			}
			.list_btn {
				:deep(.el-button--success) {
				}
				:deep(.el-button--success:hover) {
				}
				:deep(.el-button--primary) {
				}
				:deep(.el-button--primary:hover) {
				}
				:deep(.el-button--warning) {
				}
				:deep(.el-button--warning:hover) {
				}
				.r-login {
				}
			}
		}
	}
</style>
<style>

.forget_view{
    min-height: 100vh;
    position: relative;
    background: url(http://clfile.zggen.cn/20250118/2e4ceeeee8254e16adf5ec27bff6ed95.jpg) no-repeat center center / cover;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
}

.forget_view .forget_box{
    width: 600px;
    margin: 20px  40% 40px 0;
    padding: 30px 60px 30px 20px;
    display: flex;
    flex-wrap: wrap;
    justify-content: center;
    border-radius: 10px;
    background: #fff;
    border:10px solid #ddd;
}

.forget_view .outTitle_view{
    display: flex;
    align-items: center;
    padding: 0px 0px 20px;
    margin: 0 40% 0 0;
}
.forget_view .outTitle_view .outTilte{
    color: #333;
    font-size: 26px;
    font-weight: 600;
}


.forget_view .forget_box .list_item{
display: flex;
    align-items: center;
    width: 100%;
    justify-content: flex-start;
    margin: 0px 0px 20px;
}
.forget_view .forget_box .list_item .item_label{
    width: 120px;
    text-align: right;
    box-sizing: border-box;
    font-size: 16px;
}
.forget_view .forget_box .list_item .list_inp{
    height: 36px;
    line-height: 36px;
    border:none;
    border-bottom: 1px solid rgb(221, 221, 221);
    padding: 0px 10px;
    width: calc(100% - 120px);
    box-sizing: border-box;
    font-size: 15px;
}
.forget_view .forget_box .list_item .list_sel{
    line-height: 36px;
    border:none;
    border-bottom: 1px solid rgb(221, 221, 221);
    box-sizing: border-box;
    width: calc(100% - 120px);
    padding: 0px 10px;
    border-radius: 0px;
}
.forget_view .forget_box .list_item .list_sel .el-input__inner{
    font-size: 15px;
    color:#666;
}


.forget_view .forget_box .list_btn{
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    width: 100%;
    margin: 0px;
    padding: 0px 0px 0px 120px;
}

.forget_view .forget_box .list_btn .get_btn{
    margin: 0px 10px 0px 0px;
    padding: 0px 24px;
    width: auto;
    height: 40px;
    font-size: 16px;
    color: rgb(255, 255, 255);
    border-radius: 0px;
    border: 0px;
    background: var(--theme);
    cursor: pointer;
}

.forget_view .forget_box .list_btn .valid_btn{
    margin: 0px 10px 0px 0px;
    padding: 0px 24px;
    width: auto;
    height: 40px;
    font-size: 16px;
    color: rgb(255, 255, 255);
    border-radius: 0px;
    border: 0px;
    background: var(--theme);
    cursor: pointer;
}

.forget_view .forget_box .list_btn .update_btn{
    margin: 0px 10px 0px 0px;
    padding: 0px 24px;
    width: auto;
    height: 40px;
    font-size: 16px;
    color: rgb(255, 255, 255);
    border-radius: 0px;
    border: 0px;
    background: var(--theme);
    cursor: pointer;
}

.forget_view .forget_box .list_btn .r-login{
    width: 100%;
    text-align: right;
    cursor: pointer;
    padding: 10px 0px 0px;
    font-size: 15px;
    color: #666;
}
.forget_view .forget_box .list_btn .r-login:hover{
    text-decoration:underline;
}

</style>
