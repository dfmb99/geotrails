import React, {FC, useEffect, useState} from 'react';
import {StateProps, stateToProps} from "../../../../store/appStore";
import {connect} from "react-redux";
import {stats} from "../../../../http/http";
import {Line, LineChart, XAxis, YAxis} from "recharts";
import './Graphs.css'
import {Button, CircularProgress, FormControl, InputLabel, MenuItem, Select} from "@material-ui/core";

interface IProps extends StateProps {
    selected: boolean
    values: string[]
    queries: string[]
    defValue: string
}

const timestamps: number[] = [3600000, 21600000, 43200000, 86400000, 604800000, 2592000000, 15552000000, 31556952000, 63113904000]

const Graphs: FC<IProps> = (props: IProps) => {

    const [data, setData] = useState([])
    const [type, setType] = useState<string>(props.defValue === 'GCS' ? 'GCS_OBJ_COUNT' : 'GAE_INST')
    const [time, setTime] = useState<number>(21600000)
    const [click, setClick] = useState<boolean>(false)
    const [load, setLoad] = useState<boolean>(false)

    useEffect(() => {
        setType(props.defValue === 'GCS' ? 'GCS_OBJ_COUNT' : 'GAE_INST')
    }, [props.values, props.defValue])

    useEffect(() => {
        setLoad(true)
        stats(props.token, 'pt', type, Date.now() - time).then(
            res => {
                setData(res.data)
                console.log(res.data)
            }
        )
        setClick(false)
    }, [type, time, click])

    useEffect(() => {
        setLoad(false)
    }, [data])

    const parser = (secs: number) => {
        let d: Date = new Date(secs * 1000)
        if (time === 3600000 || time === 21600000 || time === 43200000 || time === 86400000) {
            d = rounder(d)
            return `${d.getHours()}:${d.getMinutes()}`
        }
        return `${d.getDay()}/${d.getMonth()}/${d.getFullYear()}`
    }

    const rounder = (d: Date) => {
        d.setMilliseconds(Math.round(d.getMilliseconds() / 1000) * 1000);
        d.setSeconds(Math.round(d.getSeconds() / 60) * 60);
        d.setMinutes(Math.round(d.getMinutes() / 15) * 15);
        return d;
    }

    const changeGraph = (event: React.ChangeEvent<{ value: unknown }>) => {
        setType(event.target.value as string)
    }

    const changeTime = (event: React.ChangeEvent<{ value: unknown }>) => {
        setTime(event.target.value as number)
    }

    return (
        <div>
            <div className='graph-flex-wrapper'>
                <FormControl className='select-flex-wrapper'>
                    <InputLabel>Type</InputLabel>
                    <Select onChange={changeGraph} value={type}>
                        {props.values.map((v: string, index: number) => (
                            <MenuItem value={props.queries[index]}>{v}</MenuItem>
                        ))}
                    </Select>
                </FormControl>
                <FormControl className='select-flex-wrapper'>
                    <InputLabel>Time</InputLabel>
                    <Select onChange={changeTime} value={time}>
                        {props.idiom.graphs.timestamps.map((t: string, index: number) => (
                            <MenuItem value={timestamps[index]}>{t}</MenuItem>
                        ))}
                    </Select>
                </FormControl>
                <Button className='graph-button-wrapper'
                        onClick={() => setClick(true)}>{props.idiom.graphs.update}</Button>
            </div>
            <div>
                <CircularProgress size={100} style={{color: '#3e8e41', position: 'absolute', top: '65%', left: '55%'}}
                                  hidden={!load}/>
                <LineChart width={1000} height={400} data={data} syncId="test">
                    <XAxis scale={"time"} tickCount={10} angle={-45} dataKey="timestamp" height={40}
                           domain={['dataMin', 'dataMax']} tickFormatter={parser}/>
                    <YAxis type="number" dataKey="data"/>
                    <Line type="monotone" dataKey="active" stroke="#3e8e41" dot={false} hide={type !== 'GAE_INST'}/>
                    <Line type="monotone" dataKey="idle" stroke="#ff7300" dot={false} hide={type !== 'GAE_INST'}/>
                    <Line type="monotone" dataKey="lameduck" stroke="#0020b3" dot={false} hide={type !== 'GAE_INST'}/>
                    <Line type="monotone" dataKey="loading" stroke="#f5e900" dot={false} hide={type !== 'GAE_INST'}/>
                    <Line type="monotone" dataKey="data" stroke="#b515d5" dot={false} hide={type === 'GAE_INST'}/>
                </LineChart>
            </div>
        </div>
    );
}

export default connect(stateToProps)(Graphs);
